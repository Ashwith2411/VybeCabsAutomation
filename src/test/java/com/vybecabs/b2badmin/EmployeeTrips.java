package com.vybecabs.b2badmin;

import com.vybecabs.Controls;
import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.testng.SkipException;
import static org.testng.Assert.*;

public class EmployeeTrips extends Controls {
    public EmployeeTrips(WebDriver driver){super(driver);}
    private static final String ADD="add-employee-";
    private static final String REQ="requests-add-";
    public void employee(Properties data,String prefix){
        String code=data.getProperty(prefix+"code"),name=data.getProperty(prefix+"name");
        fill("employees-search-input",code);
        wait.until(d->d.findElements(By.cssSelector("main tbody tr td:nth-child(2)")).isEmpty()
            ||d.findElements(By.cssSelector("main tbody tr td:first-child")).stream().anyMatch(e->code.equals(e.getText())));
        assertTrue(driver.findElements(By.cssSelector("main tbody tr td:first-child")).stream()
            .noneMatch(e->code.equals(e.getText())),"Employee code already in use");
        click("employees-add-button");
        for(String key:List.of("code","name","email","phone")) fill(ADD+key+"-input",data.getProperty(prefix+key));
        new Select(ready(ADD+"gender-select")).selectByVisibleText(data.getProperty(prefix+"gender"));
        click(ADD+"submit-button");
        hidden(ADD+"name-input");
        fill("employees-search-input",code);
        wait.withMessage("Employee missing from saved roster").until(d->
            d.findElements(By.cssSelector("main tbody tr")).stream().anyMatch(e->{
                var cells=e.findElements(By.tagName("td"));
                return cells.size()>1&&cells.get(0).getText().equals(code)&&cells.get(1).getText().equals(name);
            }));
    }
    private WebElement option(String name,String code){
        String label=name+" ("+code+")";
        return wait.withMessage("Employee missing in Ride Requests: "+code).until(d->
            new Select(d.findElement(id(REQ+"employee-select"))).getOptions().stream()
                .filter(e->e.getText().equals(label)||e.getText().startsWith(label+" —")).findFirst().orElse(null));
    }
    public void checkPickup(Properties data){
        click("requests-add-toggle-button");
        try {
            for(String key:List.of("first.","second.")){
                WebElement e=option(data.getProperty(key+"name"),data.getProperty(key+"code"));
                if(!e.isEnabled()||e.getText().contains("no home address"))
                    throw new SkipException("Set the employee pickup point in the mobile app before planning");
            }
        } finally {click(REQ+"close-button");}
    }
    public void request(Properties data,String prefix,String day,String displayDay){
        String code=data.getProperty(prefix+"code");
        fill("requests-filter-search-input",code);
        wait.until(d->d.findElements(By.cssSelector("main tbody tr td:nth-child(2)")).isEmpty()||
            d.findElements(By.cssSelector("main tbody tr")).stream().allMatch(e->e.getText().contains(code)));
        assertFalse(driver.findElements(By.cssSelector("main tbody tr")).stream()
            .anyMatch(e->e.getText().contains(displayDay)&&e.getText().contains("To office")),
            "Existing request for this employee and day. Check it before retrying.");
        click("requests-add-toggle-button");
        var e=option(data.getProperty(prefix+"name"),code);
        assertTrue(e.isEnabled());
        new Select(ready(REQ+"employee-select")).selectByVisibleText(e.getText());
        dateOrTime(REQ+"date-input",day);
        dateOrTime(REQ+"pickup-input","09:00");
        assertEquals(ready(REQ+"drop-input").getDomProperty("value"),"");
        click(REQ+"submit-button");
        wait.withMessage("Request did not appear in the company list").until(d->
            d.findElements(By.cssSelector("main tbody tr")).stream().anyMatch(r->{
                String t=r.getText();
                return t.contains(code)&&t.contains(displayDay)&&t.contains("To office")&&t.contains("09:00")&&t.contains("Requested");
            }));
        if(driver.findElements(id(REQ+"close-button")).stream().anyMatch(WebElement::isDisplayed)) click(REQ+"close-button");
    }
    public void verify(String trip,String first,String second,String vehicle){
        fill("trips-search-input",trip);
        WebElement row=wait.until(d->d.findElements(By.cssSelector("main tbody tr")).stream()
            .filter(r->Arrays.asList(r.getText().split("\\s+")).contains(trip)&&r.getText().contains("Scheduled")).findFirst().orElse(null));
        var expand=row.findElement(By.cssSelector("[data-testid^='trip-row-expand-']"));
        expand.click();
        wait.withMessage("Expected both employees and approved vehicle in the same trip").until(d->{
            String detail=row.findElement(By.xpath("following-sibling::tr[1]")).getText();
            return detail.contains(first)&&detail.contains(second)&&detail.contains(vehicle)
                &&detail.contains("pickup order (2)")&&detail.contains("To office");
        });
        expand.click();
    }
}
