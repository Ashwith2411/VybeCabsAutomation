package com.vybecabs.workflow;

import com.vybecabs.b2bops.*;
import com.vybecabs.b2badmin.EmployeeTrips;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.*;
import org.testng.*;
import org.testng.annotations.*;
import static org.testng.Assert.*;

/** Two independent logins, scoped to the exact same test company. */
@Listeners(com.vybecabs.ConsoleReasons.class)
public class CompanyToTripTest {
    private final Properties data=new Properties();
    private String mode,company;
    private LocalDate date;
    private WebDriver internal,admin;
    private PortalPage ops;
    private com.vybecabs.b2badmin.PortalPage companyPage;
    private EmployeeTrips roster;

    private WebDriver browser(){
        ChromeOptions options=new ChromeOptions();
        options.addArguments("--window-size=1600,1050");
        if(Boolean.getBoolean("headless")) options.addArguments("--headless=new");
        return new ChromeDriver(options);
    }
    private String value(String key){
        String v=data.getProperty(key,"").strip();
        assertFalse(v.isBlank(),"Missing "+key+" in workflow.local.properties");
        data.setProperty(key,v);
        return v;
    }
    @BeforeTest(alwaysRun=true)
    public void prepare() throws Exception {
        Path file=Path.of("workflow.local.properties");
        if(!Files.isRegularFile(file)) return;
        try(var reader=Files.newBufferedReader(file)){data.load(reader);}
        mode=value("mode");
        assertTrue(Set.of("create","full","requests","assign").contains(mode));
        company=value("company");
        assertTrue(company.startsWith("QA-")&&company.length()>6,"Use a unique QA- company name");
        Set<String> numbers=new HashSet<>(Set.of(com.vybecabs.TestSettings.get("b2badmin.phone"),com.vybecabs.TestSettings.get("b2cops.phone"),com.vybecabs.TestSettings.get("b2bops.phone")));
        Set<String> emails=new HashSet<>();
        if(creating()){
            value("office.address");
            assertTrue(Math.abs(Double.parseDouble(value("office.latitude")))<=90);
            assertTrue(Math.abs(Double.parseDouble(value("office.longitude")))<=180);
            for(String prefix:List.of("operator.","first.","second.")){
                String phone=value(prefix+"phone");
                assertTrue(phone.matches("[6-9][0-9]{9}")&&numbers.add(phone),"Expected distinct test phones");
            }
            for(String prefix:List.of("manager.","operator.","first.","second.")){
                String email=value(prefix+"email").toLowerCase(Locale.ROOT);
                assertTrue(email.matches("[^@ ]+@[^@ ]+\\.[^@ ]+")&&emails.add(email),"Expected distinct test emails");
            }
            for(String prefix:List.of("first.","second."))
                assertTrue(Set.of("Male","Female","Other").contains(value(prefix+"gender")));
        }
        assertNotEquals(value("first.code"),value("second.code"));
        assertNotEquals(value("first.name"),value("second.name"));
        if(!mode.equals("create")){
            LocalDate today=LocalDate.now(ZoneId.of("Asia/Kolkata"));
            date=LocalDate.parse(value("date"));
            assertTrue(date.isAfter(today)&&!date.isAfter(today.plusDays(6)),"Choose a day 1–6 days ahead in IST");
            value("vehicle");
        }
        internal=browser();
        ops=new PortalPage(internal,company);
        ops.signIn();
    }
    private boolean creating(){return mode.equals("create")||mode.equals("full");}
    private String day(String pattern){return date.format(DateTimeFormatter.ofPattern(pattern,Locale.ENGLISH));}

    @Test(priority=3000,groups="workflow")
    public void TC_FLOW_01_company(){
        if(mode==null) throw new SkipException("No approved contacts in workflow.local.properties. See Workflow.md.");
        if(creating()){
            ops.open("clients","Client Management");
            new CompanyForm(internal).create(data);
        }
        admin=browser();
        companyPage=new com.vybecabs.b2badmin.PortalPage(admin,company);
        companyPage.signIn();
        companyPage.open("employees","Employees");
        roster=new EmployeeTrips(admin);
        Reporter.log("Verified exact company "+company+" in Admin",true);
    }
    @Test(priority=3010,groups="workflow",dependsOnMethods="TC_FLOW_01_company")
    public void TC_FLOW_02_employees(){
        if(creating()){
            roster.employee(data,"first.");
            roster.employee(data,"second.");
        } else {
            companyPage.open("data-imports","Ride requests");
            roster.checkPickup(data);
        }
    }
    @Test(priority=3020,groups="workflow",dependsOnMethods="TC_FLOW_02_employees")
    public void TC_FLOW_03_requests(){
        if(mode.equals("create")) throw new SkipException("Setup complete. Set mobile pickup points before requests.");
        companyPage.open("data-imports","Ride requests");
        roster.checkPickup(data);
        if(!mode.equals("assign")){
            for(String prefix:List.of("first.","second."))
                roster.request(data,prefix,date.toString(),day("d MMM yyyy"));
        } else Reporter.log("Reusing requests. Both are checked in Trip Planning.",true);
    }
    @Test(priority=3030,groups="workflow",dependsOnMethods="TC_FLOW_03_requests")
    public void TC_FLOW_04_assignAndVerify(){
        ops.open("requirements","Trip Planning");
        String trip=new TripPlanner(internal).assign(company,date.toString(),day("d MMM"),
            value("vehicle"),value("first.code"),value("second.code"));
        Reporter.log("Created "+trip+" for "+company,true);
        companyPage.open("trips","Trips");
        roster.verify(trip,value("first.name"),value("second.name"),value("vehicle"));
    }
    @AfterTest(alwaysRun=true)
    public void close(){
        try { if(admin!=null) admin.quit(); }
        finally { if(internal!=null) internal.quit(); }
    }
}
