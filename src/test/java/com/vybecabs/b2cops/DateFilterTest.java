package com.vybecabs.b2cops;

import com.vybecabs.*;
import java.nio.file.*;
import java.time.*;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DateFilterTest extends BrowserSession {
    static DateRangeCheck.Result custom(org.openqa.selenium.WebDriver driver,String page) {
        return new DateRangeCheck(driver,page).check("quick-ride-components-ist-range-filter-input-01",
            "quick-ride-components-ist-range-filter-input-02");
    }

    private DateRangeCheck.Result checkRange(String path) {
        DateRangeCheck check = new DateRangeCheck(driver,path);
        return switch(path) {
            case "/rides" -> check.check("rides-rides-page-input-02","rides-rides-page-input-03");
            case "/ets/requests", "/ets" -> check.check("ets-date-range-filter-input-01","ets-date-range-filter-input-02");
            case "/ets/history" -> check.check("trip-history-from-input","trip-history-to-input");
            case "/ets/skipped" -> check.check("ets-skipped-rides-page-input-01","ets-skipped-rides-page-input-02");
            case "/ets/plan" -> {
                String field="ets-plan-trips-page-input-01";
                Controls ui=new Controls(driver);
                String old=ui.ready(field).getDomProperty("value");
                String day=LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(1).toString();
                try {
                    ui.dateOrTime(field,day);
                    TestIds.awaitStableResults(driver);
                    Assert.assertEquals(ui.ready(field).getDomProperty("value"),day);
                    yield new DateRangeCheck.Result("CONTROL_ONLY","Single planning date "+day);
                } finally {ui.dateOrTime(field,old);}
            }
            default -> custom(driver,path);
        };
    }

    @Test(priority=490,groups="date-filters")
    public void checkDateRanges() throws Exception {
        Path report=Path.of("target","date-filters.csv");
        Files.createDirectories(report.getParent());
        Files.writeString(report,"Path,Result,Details\n");
        int issues=0;
        for(String path:List.of("/sos","/quick-ride","/quick-ride/unsatisfied","/quick-ride/broadcast",
                "/rides","/ets/requests","/ets","/ets/plan","/ets/history","/ets/skipped")){
            DateRangeCheck.Result result;
            try {
                ops.visit(path);
                ops.loaded();
                result=checkRange(path);
            } catch(RuntimeException | AssertionError e) {
                issues++;
                result=new DateRangeCheck.Result("FAIL",ConsoleReasons.describe(e));
                ConsoleReasons.check("FAIL",path,"Date range","",result.details());
            }
            Files.writeString(report,path+","+result.status()+",\""+result.details().replace("\"","\"\"")+"\"\n",
                StandardOpenOption.APPEND);
        }
        Assert.assertEquals(issues,0,"See target/date-filters.csv");
    }
}

