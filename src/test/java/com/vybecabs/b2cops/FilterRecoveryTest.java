package com.vybecabs.b2cops;

import com.vybecabs.TestIds;

import java.nio.file.*;
import java.util.*;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FilterRecoveryTest extends BrowserSession {
    private final Path report = Path.of("target","filter-recovery.csv");
    private int issues;

    @Test(priority=480, groups="filter-recovery")
    public void verifyDisplayedRows() throws Exception {
        Files.createDirectories(report.getParent());
        Files.writeString(report,"Module,Control,Option,Result,Details\n");
        ops.visit("/ets");
        check("Subscriptions");
        verify("Subscriptions","ets-ets-page-select-02","STATUS",0,List.of("Active"));
        ops.visit("/rides");
        check("Rides");
        verify("Rides","rides-rides-page-select-02","RIDE",-1,List.of());
        verify("Rides","rides-rides-page-select-04","PAYMENT",0,List.of());
        verify("Rides","rides-rides-page-select-05","PAYMENT",-1,List.of());
        Assert.assertEquals(issues,0,"Review target/filter-recovery.csv");
    }

    private Select control(String id) {
        return new Select(driver.findElement(TestIds.exact(id)));
    }

    private List<String> cells(String name, int part) {
        return TestIds.column(driver,name).stream().map(value -> {
            String[] lines=value.split("\\R");
            return lines[part<0 ? lines.length-1 : part].split(" · ")[0].strip();
        }).toList();
    }

    private void verify(String module,String id,String column,int part,List<String> requested) throws Exception {
        var options=requested.isEmpty()?control(id).getOptions().stream().map(WebElement::getText).toList():requested;
        String original=control(id).getFirstSelectedOption().getText();
        for(String label:options) {
            String result,detail;
            try {
                control(id).selectByVisibleText(label);
                long earliest=System.nanoTime()+Duration.ofMillis(900).toNanos();
                new WebDriverWait(driver,Duration.ofSeconds(30)).until(d->System.nanoTime()>earliest &&
                    control(id).getFirstSelectedOption().getText().equals(label) &&
                    TestIds.settled(d));
                var values=cells(column,part);
                if(values==null || values.isEmpty()){
                    result="NO_DATA"; detail="No visible values in "+column;
                } else {
                    boolean all=label.startsWith("All ");
                    long mismatches=values.stream().filter(v->!label.equalsIgnoreCase(v)).count();
                    result=all?"CONTROL_PASS":mismatches==0?"PASS":"REVIEW";
                    detail=values.size()+" visible rows, "+(all?"default":mismatches+" mismatches");
                    if(module.equals("Subscriptions")) detail+=". Statuses "+String.join(" / ",new LinkedHashSet<>(values));
                }
            } catch(IllegalStateException e) {
                com.vybecabs.ConsoleReasons.check("BLOCKED", module, id, label, com.vybecabs.ConsoleReasons.describe(e));
                throw e;
            } catch(WebDriverException e) {
                result="BLOCKED"; detail=com.vybecabs.ConsoleReasons.describe(e);
            }
            com.vybecabs.ConsoleReasons.check(result, module, id, label, detail);
            if(result.equals("REVIEW") || result.equals("BLOCKED")) issues++;
            var row=List.of(module,id,label,result,detail).stream().map(s->"\""+s.replace("\"","\"\"")+"\"").toList();
            Files.writeString(report,String.join(",",row)+System.lineSeparator(),StandardOpenOption.APPEND);
        }
        control(id).selectByVisibleText(original);
        ops.loaded();
    }
}
