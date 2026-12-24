package com.vybecabs.b2cops;

import java.nio.file.*;
import java.time.*;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DateFilterTest extends BrowserSession {
    private static final By DATES=By.cssSelector("main input[type=date]");
    private static final By CUSTOM=By.cssSelector("main select[data-testid='quick-ride-components-ist-range-filter-select-01']");
    private List<WebElement> dates(){
        return driver.findElements(DATES).stream().filter(WebElement::isDisplayed).toList();
    }
    private void setDate(int index,String value){
        WebElement field=dates().get(index);
        ((JavascriptExecutor)driver).executeScript("""
            const [field,value]=arguments;
            Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(field,value);
            for(const type of ['input','change']) field.dispatchEvent(new Event(type,{bubbles:true}));
            """,field,value);
    }
    private long rows(){
        return (Long)((JavascriptExecutor)driver).executeScript("""
            return Array.from(document.querySelectorAll('main tbody tr')).filter(
              row=>row.getClientRects().length && row.cells.length>1).length;
            """);
    }
    @Test(priority=490,groups="date-filters")
    public void checkDateRanges() throws Exception {
        Path report=Path.of("target","date-filters.csv");
        Files.createDirectories(report.getParent());
        Files.writeString(report,"Path,Result,Details\n");
        int issues=0;
        for(String path:List.of("/sos","/quick-ride","/quick-ride/unsatisfied","/quick-ride/broadcast",
                "/rides","/ets/requests","/ets","/ets/plan","/ets/history","/ets/skipped")){
            String result="BLOCKED", detail="Date inputs unavailable";
            String previous=null;
            List<String> original=List.of();
            try {
                ops.visit(path);
                ops.loaded();
                long before=rows();
                if(!driver.findElements(CUSTOM).isEmpty()){
                    Select select=new Select(driver.findElement(CUSTOM));
                    previous=select.getFirstSelectedOption().getText();
                    select.selectByVisibleText("Custom range");
                }
                original=dates().stream().map(e->e.getDomProperty("value")).toList();
                if(original.size()==2 || original.size()==1 && path.equals("/ets/plan")){
                    String day=original.size()==1 ? LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(1).toString() : "2000-01-01";
                    setDate(0,day);
                    if(original.size()==2) setDate(1,day);
                    settle();
                    boolean accepted=dates().size()==original.size() && dates().stream().allMatch(e->day.equals(e.getDomProperty("value")));
                    long after=rows();
                    result=!accepted?"REVIEW":original.size()==1 || before==0?"CONTROL_PASS":after==0?"EMPTY_RESULT":"REVIEW";
                    detail=day+" / "+original.size()+" fields / visible rows "+before+" to "+after;
                }
            } catch(RuntimeException e){detail=e.getClass().getSimpleName();}
            finally {
                try {
                    if(previous!=null) new Select(driver.findElement(CUSTOM)).selectByVisibleText(previous);
                    else for(int i=original.size()-1;i>=0;i--) setDate(i,original.get(i));
                    settle();
                } catch(RuntimeException e){result="BLOCKED";detail+=" / reset failed";}
            }
            Files.writeString(report,path+","+result+","+detail+System.lineSeparator(),StandardOpenOption.APPEND);
            if(result.equals("REVIEW")||result.equals("BLOCKED")) issues++;
        }
        Assert.assertEquals(issues,0,"See target/date-filters.csv");
    }
    private void settle(){
        ((JavascriptExecutor)driver).executeAsyncScript("const done=arguments[0];setTimeout(()=>done(true),850)");
        ops.loaded();
    }
}
