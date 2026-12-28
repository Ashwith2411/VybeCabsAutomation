package com.vybecabs;

import java.io.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.*;
import static org.testng.Assert.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class Controls {
    public final WebDriver driver;
    public final WebDriverWait wait;
    public Controls(WebDriver driver) {
        this.driver=driver;
        wait=new WebDriverWait(driver,Duration.ofSeconds(25));
        wait.ignoring(StaleElementReferenceException.class);
    }
    public By id(String key){return TestIds.exact(key);}
    public WebElement ready(String key){return wait.until(elementToBeClickable(id(key)));}
    public void click(String key){ready(key).click();}
    public void hidden(String key){wait.until(invisibilityOfElementLocated(id(key)));}
    public void fill(String key,String text){
        WebElement e=ready(key);
        e.sendKeys(Keys.chord(Keys.CONTROL,"a"),Keys.BACK_SPACE);
        e.sendKeys(text);
        wait.until(d->text.equals(d.findElement(id(key)).getDomProperty("value")));
    }
    public void dateOrTime(String key,String value){
        WebElement e=ready(key);
        assertTrue(Set.of("date","time").contains(e.getDomProperty("type")));
        ((JavascriptExecutor)driver).executeScript("""
          const e=arguments[0];
          Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(e,arguments[1]);
          for(const type of ['input','change']) e.dispatchEvent(new Event(type,{bubbles:true}));
          """,e,value);
        assertEquals(e.getDomProperty("value"),value);
    }
    // A generated checklist, not a claim that the control's business action succeeded.
    public void inventory(String area) {
        String rows=(String)((JavascriptExecutor)driver).executeScript("""
          const all=document.querySelectorAll('[data-testid]');
          let out=[], counts={};
          for(const e of all){
            const s=getComputedStyle(e),r=e.getBoundingClientRect();
            if(!r.width||!r.height||s.visibility==='hidden'||(e.matches('tr')&&s.cursor!=='pointer'))continue;
            const tag=e.getAttribute('role')||e.type||e.localName;
            const key=e.getAttribute('data-testid');
            const n=counts[key]=(counts[key]||0)+1;
            const state=e.matches(':disabled,[aria-disabled=true]')?'disabled':s.pointerEvents==='none'?'pointer blocked':'visible';
            const action=state==='disabled'?'Check disabled state and prerequisite':e.matches('select')?'Select each option, compare results, restore':e.matches('input,textarea')?'Check valid, invalid, clear and restore':e.matches('a')?'Verify destination and return':'Activate on test data and verify outcome or cancel';
            out.push([location.pathname,key,n,tag,state,action].join('\\t'));
          }
          return out.join('\\n');
          """);
        assertFalse(rows.isBlank(),"No controls found for "+area);
        Path dir=Path.of("target","controls");
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve(area+".tsv"),"Path\tLocator\tOccurrence\tType\tState\tManual verification\n"+rows+"\n");
        } catch(IOException ex){throw new UncheckedIOException(ex);}
    }
    public void dialog(String open,String inside,String close,String area) {
        click(open);
        try {
            wait.until(visibilityOfElementLocated(id(inside)));
            inventory(area);
        } finally {
            click(close);
            hidden(inside);
        }
    }
    public void toggle(String key){
        var box=ready(key);
        boolean initial=box.isSelected();
        try {
            box.click();
            wait.until(d->d.findElement(id(key)).isSelected()!=initial);
        } finally {
            if(ready(key).isSelected()!=initial) click(key);
            assertEquals(ready(key).isSelected(),initial);
        }
    }
    private String firstResult(){
        return wait.withMessage("Pagination requires data-testid on result rows").until(d->{
            var rows=TestIds.rows(d);
            return rows.isEmpty()?null:rows.get(0).getText();
        });
    }
    public void pages(String prev,String next){
        if(driver.findElements(id(next)).isEmpty())
            throw new SkipException("Next-page control is absent. Check pagination visibility and data-testid=" + next);
        if(!driver.findElement(id(next)).isEnabled())
            throw new SkipException("Next-page control is disabled. No further results available for "+next);

        String initial=firstResult();
        click(next);
        try {
            wait.until(d->!firstResult().isBlank()&&!firstResult().equals(initial));
        } finally {
            click(prev);
            wait.until(d->firstResult().equals(initial));
        }
    }
    public void reports(String prefix,String close,String from,String to,String area){
        var cards=driver.findElements(TestIds.prefix(prefix)).stream()
            .filter(WebElement::isDisplayed).map(card->card.getDomAttribute("data-testid")).toList();
        assertFalse(cards.isEmpty(), "No reports for "+prefix);
        assertEquals(new HashSet<>(cards).size(), cards.size(), "Repeated report IDs");
        var failures=new ArrayList<String>();
        for(String card: cards){
            try {
                clickCentered(id(card));
                ready(close);
                inventory(area+"-"+card);
                new DateRangeCheck(driver,area+" "+card).check(from,to);
            } catch (RuntimeException | AssertionError error) {
                String reason=ConsoleReasons.describe(error);
                ConsoleReasons.check("FAIL",area,card,"Date range",reason);
                failures.add(card+" - "+reason);
            } finally {
                if(driver.findElements(id(close)).stream().anyMatch(WebElement::isDisplayed)){
                    click(close);
                    hidden(close);
                }
            }
        }
        assertTrue(failures.isEmpty(), String.join(" | ",failures));
    }
    public void blankForm(String open,String submit,String cancel,String... errors){
        click(open);
        try {
            click(submit);
            for(String error:errors) wait.until(d->TestIds.text(d).contains(error));
            ready(cancel);
        } finally {click(cancel);hidden(cancel);}
    }
    public void expandAndRestore(By by){
        if(driver.findElements(by).isEmpty()) throw new SkipException("No expandable records: "+by);
        WebElement e=wait.until(elementToBeClickable(by));
        String initial=e.getDomAttribute("aria-expanded");
        assertNotNull(initial);
        clickCentered(by);
        try {
            wait.until(d->!initial.equals(d.findElement(by).getDomAttribute("aria-expanded")));
        } finally {
            clickCentered(by);
            wait.until(d->initial.equals(d.findElement(by).getDomAttribute("aria-expanded")));
        }
    }
    public void clickCentered(By by) {
        wait.ignoring(ElementClickInterceptedException.class).until(d -> {
            WebElement button = d.findElement(by);
            ((JavascriptExecutor)d).executeScript("arguments[0].scrollIntoView({block: 'center', behavior: 'instant'})", button);
            button.click();
            return true;
        });
    }
    public void chip(String key,String label) {
        By by=id(key);
        WebElement button=wait.until(elementToBeClickable(by));
        assertEquals(button.getDomAttribute("aria-pressed"),"false");
        String range=button.getDomAttribute("title");
        clickCentered(by);
        try {
            wait.until(d->"true".equals(d.findElement(by).getDomAttribute("aria-pressed")));
            TestIds.awaitStableResults(driver);
            var rows=TestIds.rows(driver);
            if(rows.isEmpty()){
                assertTrue(TestIds.text(driver).contains("0 requests"),"Missing empty state");
                Reporter.log(label+" has no records for this period",true);
            }
            for(WebElement row:rows){
                if(range!=null&&range.contains(" to ")){
                    String time=TestIds.cells(row).get(3);
                    assertTrue(time.matches("\\d{2}:\\d{2}"));
                    String[] bounds=range.split(" to ");
                    boolean after=time.compareTo(bounds[0])>=0,before=time.compareTo(bounds[1])<=0;
                    assertTrue(bounds[0].compareTo(bounds[1])<=0?after&&before:after||before,label+" returned "+time);
                } else {
                    assertTrue(TestIds.cells(row).stream()
                        .anyMatch(cell->cell.equalsIgnoreCase(label)), "Status mismatch for "+label);
                }
            }
        } finally {
            if("true".equals(driver.findElement(by).getDomAttribute("aria-pressed"))) clickCentered(by);
            wait.until(d->"false".equals(d.findElement(by).getDomAttribute("aria-pressed")));
            TestIds.awaitStableResults(driver);
        }
    }
    private void settled(){
        wait.until(d->{
            String t=TestIds.text(d);
            return !t.contains("Loading")&&!t.contains("Refreshing")&&!t.contains("Session no longer valid");
        });
    }
    public void clearFilters(){
        By clear=id("requests-status-clear-button");
        wait.until(elementToBeClickable(clear)).click();
        wait.until(invisibilityOfElementLocated(clear));
        assertTrue(driver.findElements(TestIds.prefix("requests-status-chip-")).stream()
            .noneMatch(e->"true".equals(e.getDomAttribute("aria-pressed"))));
        settled();
    }
}
