package com.vybecabs.b2badmin;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.testng.annotations.*;
import java.time.Duration;

@Listeners({ModuleOrder.class, com.vybecabs.ConsoleReasons.class})
public abstract class PortalSession {
    protected static PortalPage page;
    protected static WebDriver driver;

    @BeforeSuite(alwaysRun=true)
    public void login() {
        ChromeOptions options=new ChromeOptions();
        options.addArguments("--window-size=1600,1050");
        if(Boolean.getBoolean("headless")) options.addArguments("--headless=new");
        driver=new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(90));
        page=new PortalPage(driver);
        page.signIn();
    }

    @BeforeMethod
    public void checkSession() {
        page.authenticated();
    }

    @AfterSuite(alwaysRun=true)
    public void close() {
        if(driver!=null) driver.quit();
    }
}
