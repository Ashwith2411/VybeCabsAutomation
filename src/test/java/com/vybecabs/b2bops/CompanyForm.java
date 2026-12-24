package com.vybecabs.b2bops;

import com.vybecabs.Controls;
import java.util.Properties;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import static org.testng.Assert.*;

public class CompanyForm extends Controls {
    private static final String FORM="clients-create-company-modal-";
    private static final String FIELD=FORM+"input-";
    private static final String RATE="clients-slab-pricing-fields-input-";
    public CompanyForm(WebDriver driver){super(driver);}

    private void slabs(){
        fill(RATE+"5","2");
        fill(RATE+"20","10");
        fill(RATE+"1200","900");
        var rates=wait.until(d->d.findElements(id(RATE+"l255")).size()==2
            ? d.findElements(id(RATE+"l255")) : null);
        rates.get(0).sendKeys("300");
        rates.get(1).sendKeys("600");
        assertEquals(rates.get(0).getDomProperty("value"),"300");
        assertEquals(rates.get(1).getDomProperty("value"),"600");
    }
    public void checkSlabs(){
        click("clients-button-create-company");
        try {
            slabs();
            String body=driver.findElement(By.tagName("body")).getText();
            assertTrue(body.contains("0–10 km") && body.contains("10–20 km"));
            assertTrue(body.contains("exactly 10 km falls in slab 2"));
            Select mode=new Select(ready(FORM+"select-capacitymode"));
            mode.selectByIndex(1);
            assertTrue(mode.getFirstSelectedOption().getText().contains("Comfort"));
            inventory("b2bops-Pricing");
        } finally {
            click(FORM+"button-cancel");
            hidden(FIELD+"companyname");
        }
    }
    private boolean exists(String company){
        return driver.findElements(By.cssSelector("main tbody tr td:first-child")).stream()
            .anyMatch(e->e.getText().lines().anyMatch(company::equals));
    }
    public void create(Properties p){
        String company=p.getProperty("company");
        fill("clients-input-search-companies",company);
        wait.until(d->exists(company)||d.findElements(By.cssSelector("main tbody tr td:nth-child(2)")).isEmpty());
        assertFalse(exists(company),"Company already exists. Use resume mode.");
        click("clients-button-create-company");
        fill(FIELD+"companyname",company);
        fill(FIELD+"it","IT");
        fill(FIELD+"companydetails","Employee commute acceptance test");
        fill(FIELD+"head-office","Head Office");
        fill(FIELD+"officeaddress",p.getProperty("office.address"));
        fill(FIELD+"12-9716",p.getProperty("office.latitude"));
        fill(FIELD+"77-5946",p.getProperty("office.longitude"));
        fill(FIELD+"manageremail",p.getProperty("manager.email"));
        fill(FIELD+"9876543210",com.vybecabs.TestSettings.get("b2badmin.phone"));
        fill(FIELD+"operatoremail",p.getProperty("operator.email"));
        fill(FIELD+"9876543210-2",p.getProperty("operator.phone"));
        slabs();
        click(FORM+"button-l204");
        hidden(FIELD+"companyname");
        wait.withMessage("Created company missing from Companies").until(d->exists(company));
    }
}
