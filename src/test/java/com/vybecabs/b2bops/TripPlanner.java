package com.vybecabs.b2bops;

import com.vybecabs.TestIds;

import com.vybecabs.Controls;
import java.util.*;
import org.openqa.selenium.*;
import org.testng.SkipException;
import static org.testng.Assert.*;

public class TripPlanner extends Controls {
    private static final String MAN="requirements-manual-tab-";
    private static final String LIST="requirements-requirements-list-";
    private static final String CLEAR=MAN+"button-clear-ticks";
    private static final String CREATE=MAN+"button-create-trip";
    private static final String LOOKUP=MAN+"button-find-available-drivers";
    private static final String DRIVER="driver-select-";
    public TripPlanner(WebDriver driver){super(driver);}

    public void preview(){
        var boxes=driver.findElements(TestIds.prefix("request-select-")).stream()
            .filter(WebElement::isEnabled).filter(WebElement::isDisplayed).toList();
        if(boxes.isEmpty()) throw new SkipException("No eligible requests for a planning preview");
        assertTrue(boxes.stream().noneMatch(WebElement::isSelected));
        boxes.get(0).click();
        try {
            ready(CLEAR);
            inventory("b2bops-SelectedRequest");
            assertFalse(driver.findElement(id(CREATE)).isEnabled(),"Trip enabled without a driver");
            click(MAN+"segmented-l238-EXISTING");
            assertFalse(driver.findElement(id(MAN+"button-ask-to-add")).isEnabled());
            click(MAN+"segmented-l238-NEW");
            click(LOOKUP);
            wait.until(d->!d.findElements(TestIds.prefix(DRIVER)).isEmpty() ||
                TestIds.text(d).toLowerCase(Locale.ROOT).contains("no driver"));
            inventory("b2bops-AvailableDrivers");
            assertFalse(driver.findElement(id(CREATE)).isEnabled());
        } finally {
            click(CLEAR);
            hidden(CLEAR);
            assertTrue(driver.findElements(TestIds.prefix("request-select-")).stream().noneMatch(WebElement::isSelected));
        }
    }
    private WebElement row(String code,String date,String status){
        return wait.withMessage("Missing unique "+status+" request for "+code).until(d->{
            var rows=TestIds.rows(d).stream().filter(r->{
                var lines=r.getText().lines().map(String::strip).toList();
                return lines.stream().anyMatch(l->Arrays.asList(l.split("\\s+")).contains(code))
                    && TestIds.cells(r).stream().anyMatch(line->line.equals(date)||line.equals("0"+date)) && r.getText().contains("To office")
                    && r.getText().contains("09:00") && r.getText().contains(status);
            }).toList();
            return rows.size()==1?rows.get(0):null;
        });
    }
    public String assign(String company,String day,String date,String vehicle,String first,String second){
        assertEquals(ready("header-client-pill").getText().strip(),company);
        dateOrTime(LIST+"input-plan-list-to",day);
        dateOrTime(LIST+"input-plan-list-from",day);
        new org.openqa.selenium.support.ui.Select(ready(LIST+"select-plan-list-direction")).selectByVisibleText("To office");
        for(String code:List.of(first,second)){
            WebElement box=row(code,date,"Not planned yet").findElement(TestIds.prefix("request-select-"));
            assertTrue(box.isEnabled()&&!box.isSelected());
            box.click();
        }
        ready(CLEAR);
        assertEquals(driver.findElements(TestIds.prefix("request-select-")).stream().filter(WebElement::isSelected).count(),2L);
        click(LOOKUP);
        WebElement driverChoice=wait.withMessage("Approved vehicle unavailable for both riders").until(d->{
            var choices=d.findElements(TestIds.prefix("available-driver-row-")).stream().filter(e->e.isDisplayed() &&
                Arrays.asList(e.getText().split("\\s+")).contains(vehicle)).toList();
            return choices.size()==1?choices.get(0).findElement(TestIds.prefix(DRIVER)):null;
        });
        driverChoice.click();
        assertTrue(driverChoice.isSelected());
        assertEquals(ready("header-client-pill").getText().strip(),company);
        click(CREATE);
        String trip=null;
        for(String code:List.of(first,second)){
            var match=java.util.regex.Pattern.compile("TRP-[0-9]+").matcher(row(code,date,"Planned").getText());
            assertTrue(match.find(),"Planned request has no trip ID");
            if(trip==null) trip=match.group(); else assertEquals(match.group(),trip);
        }
        return trip;
    }
}
