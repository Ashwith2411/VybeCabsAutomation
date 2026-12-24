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
    public By id(String key){return By.cssSelector("[data-testid='"+key+"']");}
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
          const all=document.querySelectorAll('a[href],button,input:not([type=hidden]),select,textarea,summary,[role=button],[role=tab],[role=menuitem],[role=switch],[role=checkbox],[role=link],[onclick],[tabindex],label[for], [contenteditable=true],tr');
          let out=[], counts={};
          for(const e of all){
            const s=getComputedStyle(e),r=e.getBoundingClientRect();
            if(!r.width||!r.height||s.visibility==='hidden'||(e.matches('tr')&&s.cursor!=='pointer'))continue;
            const tag=e.getAttribute('role')||e.type||e.localName;
            const key=e.getAttribute('data-testid')||e.id||e.localName;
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
    public void pages(String prev,String next){
        if(driver.findElements(id(next)).isEmpty()||!driver.findElement(id(next)).isEnabled())
            throw new SkipException("Only one page available for "+next);
        By row=By.cssSelector("main tbody tr");
        String initial=wait.until(visibilityOfElementLocated(row)).getText();
        click(next);
        try {
            wait.until(d->!d.findElement(row).getText().isBlank()&&!d.findElement(row).getText().equals(initial));
        } finally {
            click(prev);
            wait.until(d->d.findElement(row).getText().equals(initial));
        }
    }
    public void reports(String prefix,String close,String from,String to,String area){
        By cards=By.cssSelector("button[data-testid^='"+prefix+"']");
        int size=driver.findElements(cards).size();
        assertTrue(size>0);
        for(int i=0;i<size;i++){
            driver.findElements(cards).get(i).click();
            try {
                ready(close);
                inventory(area+"-"+(i+1));
                if(!driver.findElements(id(from)).isEmpty()){
                    assertEquals(ready(from).getDomProperty("type"),"date");
                    assertTrue(ready(from).getDomProperty("value").compareTo(ready(to).getDomProperty("value"))<=0);
                }
            } finally {click(close);hidden(close);}
        }
    }

    public void blankForm(String open,String submit,String cancel,String... errors){
        click(open);
        try {
            click(submit);
            for(String error:errors) wait.until(textToBePresentInElementLocated(By.tagName("body"),error));
            ready(cancel);
        } finally {click(cancel);hidden(cancel);}
    }
    public void expandAndRestore(String selector){
        By by=By.cssSelector(selector);
        if(driver.findElements(by).isEmpty()) throw new SkipException("No expandable records: "+selector);
        WebElement e=wait.until(elementToBeClickable(by));
        String initial=e.getDomAttribute("aria-expanded");
        assertNotNull(initial);
        e.click();
        try {
            wait.until(d->!initial.equals(d.findElement(by).getDomAttribute("aria-expanded")));
        } finally {
            wait.until(elementToBeClickable(by)).click();
            wait.until(d->initial.equals(d.findElement(by).getDomAttribute("aria-expanded")));
        }
    }
    public void chip(String label) {
        By by=By.xpath("//main//*[@role='group']//button[normalize-space(.)=\""+label+"\"]");
        WebElement button=wait.until(elementToBeClickable(by));
        assertEquals(button.getDomAttribute("aria-pressed"),"false");
        String range=button.getDomAttribute("title");
        button.click();
        try {
            wait.until(d->"true".equals(d.findElement(by).getDomAttribute("aria-pressed")));
            settled();
            var rows=driver.findElements(By.cssSelector("main tbody tr"));
            if(rows.isEmpty()){
                assertTrue(driver.findElement(By.tagName("main")).getText().contains("0 requests"),"Missing empty state");
                Reporter.log(label+" has no records for this period",true);
            }
            for(WebElement row:rows){
                if(range!=null&&range.contains(" to ")){
                    String time=row.findElements(By.tagName("td")).get(3).getText().strip();
                    assertTrue(time.matches("\\d{2}:\\d{2}"));
                    String[] bounds=range.split(" to ");
                    boolean after=time.compareTo(bounds[0])>=0,before=time.compareTo(bounds[1])<=0;
                    assertTrue(bounds[0].compareTo(bounds[1])<=0?after&&before:after||before,label+" returned "+time);
                } else {
                    assertTrue(row.findElements(By.tagName("td")).stream()
                        .anyMatch(cell->cell.getText().strip().equalsIgnoreCase(label)), "Status mismatch for "+label);
                }
            }
        } finally {
            if("true".equals(driver.findElement(by).getDomAttribute("aria-pressed"))) wait.until(elementToBeClickable(by)).click();
            wait.until(d->"false".equals(d.findElement(by).getDomAttribute("aria-pressed")));
            settled();
        }
    }
    private void settled(){
        wait.until(d->{
            String t=d.findElement(By.tagName("main")).getText();
            return !t.contains("Loading")&&!t.contains("Refreshing")&&!t.contains("Session no longer valid");
        });
    }
    public void clearFilters(){
        By clear=By.xpath("//main//*[@role='group']//button[normalize-space(.)='Clear']");
        wait.until(elementToBeClickable(clear)).click();
        wait.until(invisibilityOfElementLocated(clear));
        assertTrue(driver.findElements(By.cssSelector("main [role=group] [aria-pressed=true]")).isEmpty());
        settled();
    }
}
