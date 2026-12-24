package com.vybecabs.b2bops;

import java.net.URI;
import java.time.Duration;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Reporter;
import org.testng.SkipException;
import static org.testng.Assert.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public final class PortalPage {
    private static final String BASE=com.vybecabs.TestSettings.get("b2bops.url");
    private static final String PHONE=com.vybecabs.TestSettings.get("b2bops.phone");
    private static final String OTP=com.vybecabs.TestSettings.get("otp");
    private final String CLIENT;
    private static final String SIGN_OUT="header-sign-out";
    private final WebDriver driver;
    private final WebDriverWait wait;
    public PortalPage(WebDriver driver) { this(driver,"ashwith"); }
    public PortalPage(WebDriver driver,String company) {
        this.CLIENT=company;
        this.driver=driver;
        wait=new WebDriverWait(driver,Duration.ofSeconds(40));
        wait.ignoring(StaleElementReferenceException.class);
    }
    private By id(String key){ return By.cssSelector("[data-testid='"+key+"']"); }
    private WebElement ready(String key){ return wait.until(elementToBeClickable(id(key))); }
    private boolean visible(String key){ return driver.findElements(id(key)).stream().anyMatch(WebElement::isDisplayed); }
    public void click(String key){ ready(key).click(); }
    public void show(String key){ wait.until(visibilityOfElementLocated(id(key))); }
    public void text(String value){ wait.until(textToBePresentInElementLocated(By.tagName("main"),value)); }
    private void origin(){
        assertTrue(driver.getCurrentUrl().startsWith(BASE+"/"),"Unexpected portal origin");
    }
    public void signIn(){
        driver.get(BASE+"/login");
        ready("login-phone-input");
        new com.vybecabs.Controls(driver).inventory("b2bops-Login");
        WebElement phone=ready("login-phone-input");
        origin();
        phone.sendKeys(PHONE);
        click("login-send-code");
        wait.until(d->visible("login-otp-input")||visible(SIGN_OUT));
        if(visible("login-otp-input")){
            origin();
            new com.vybecabs.Controls(driver).inventory("b2bops-OTP");
            ready("login-otp-input").sendKeys(OTP);
            click("login-verify");
        }
        
        authenticated();
        text("Overview");
        show("overview-input-search-client-accounts-by-company-name");
    }
    public void authenticated(){
        show(SIGN_OUT);
        origin();
        assertFalse(visible("login-phone-input"));
        
    }
    private void choose(By locator){
        wait.until(d->d.findElements(locator).stream().filter(WebElement::isDisplayed)
            .filter(e->e.getText().strip().equals(CLIENT)).findFirst().orElse(null)).click();
    }
    public void open(String destination,String title){
        String key="sidebar-nav--"+destination;
        WebElement link=ready(key);
        String path=URI.create(link.getAttribute("href")).getPath();
        if(!URI.create(driver.getCurrentUrl()).getPath().equals(path)) link.click();
        wait.until(d->URI.create(d.getCurrentUrl()).getPath().equals(path));
        if(!title.isEmpty()) wait.until(d->d.findElement(By.cssSelector("main h1")).getText().strip().equals(title));
        authenticated();
        if(!Set.of("dashboard","clients","drivers","drivers-applications").contains(destination)){
            if(!ready("header-client-pill").getText().strip().equals(CLIENT)){
                click("header-client-pill");
                choose(By.cssSelector("[data-testid^='header-client-option-']"));
            }
            wait.until(d->d.findElement(id("header-client-pill")).getText().strip().equals(CLIENT));
        }
        loaded();
    }
    private void loaded(){
        wait.until(d->{
            String body=d.findElement(By.tagName("main")).getText();
            return !body.isBlank() && !body.contains("Loading") && !body.contains("Refreshing");
        });
        String body=driver.findElement(By.tagName("main")).getText().toLowerCase(Locale.ROOT);
        assertFalse(body.contains("session no longer valid")||body.contains("couldn’t load")||body.contains("failed to load")||body.contains("could not load")||body.contains("something went wrong"),"Module failed to load");
    }
    private List<WebElement> rows(){
        return driver.findElements(By.cssSelector("main tbody tr")).stream()
            .filter(WebElement::isDisplayed).filter(r->r.findElements(By.tagName("td")).size()>1).toList();
    }
    public void search(String key){
        WebElement box=ready(key);
        loaded();
        if(rows().isEmpty()) throw new SkipException("No baseline rows for "+key);
        String original=rows().get(0).getText();
        try {
            box.sendKeys("QANOMATCH"+UUID.randomUUID().toString().replace("-",""));
            wait.until(d->rows().isEmpty());
            loaded();
            assertTrue(rows().isEmpty());
        } finally {
            ready(key).sendKeys(Keys.chord(Keys.CONTROL,"a"),Keys.BACK_SPACE);
        }
        wait.until(d->rows().stream().anyMatch(r->r.getText().equals(original)));
    }
    public void options(String key,String header){
        Select select=new Select(ready(key));
        String original=select.getFirstSelectedOption().getText();
        List<String> labels=select.getOptions().stream().filter(WebElement::isEnabled).map(WebElement::getText).toList();
        assertFalse(labels.isEmpty());
        try {
            for(String label:labels){
                new Select(ready(key)).selectByVisibleText(label);
                wait.until(d->new Select(d.findElement(id(key))).getFirstSelectedOption().getText().equals(label));
                loaded();
                String evidence="selection only";
                if(!header.isEmpty()&&!label.equals(original)&&!label.startsWith("All ")&&!label.equals("Live: all")){
                    var headers=driver.findElements(By.cssSelector("main table thead th")).stream()
                        .map(e->e.getText().strip().toUpperCase(Locale.ROOT)).toList();
                    int index=headers.indexOf(header);
                    var records=rows();
                    if(records.isEmpty()) evidence="no matching rows";
                    else if(index>=0){
                        for(var row:records){
                            String actual=row.findElements(By.tagName("td")).get(index).getText().strip();
                            assertTrue(actual.lines().anyMatch(label::equalsIgnoreCase),key+" expected "+label+" in "+header);
                        }
                        evidence=records.size()+" matching rows";
                    }
                }
                Reporter.log(key+" / "+label+" / "+evidence,true);
            }
        } finally {
            new Select(ready(key)).selectByVisibleText(original);
            loaded();
        }
    }
    public void dates(String from,String to){
        String a=ready(from).getDomProperty("value"), b=ready(to).getDomProperty("value");
        assertEquals(ready(from).getDomProperty("type"),"date");
        assertEquals(ready(to).getDomProperty("type"),"date");
        if(!a.isEmpty()&&!b.isEmpty()) assertTrue(a.compareTo(b)<=0,"Start date exceeds end date");
    }
    public void tabs(String prefix,String reset){
        By buttons=By.cssSelector("main [data-testid^='"+prefix+"']");
        var keys=driver.findElements(buttons).stream().filter(WebElement::isDisplayed)
            .map(e->e.getDomAttribute("data-testid")).toList();
        assertTrue(keys.size()>1,"Missing filters "+prefix);
        try {
            for(String key:keys){
                click(key);
                loaded();
                show(key);
                Reporter.log("Opened "+key,true);
            }
        } finally { if(!reset.isEmpty()) click(reset); }
    }
    public void signOut(){
        click(SIGN_OUT);
        show("login-phone-input");
        assertFalse(visible(SIGN_OUT));
    }
}
