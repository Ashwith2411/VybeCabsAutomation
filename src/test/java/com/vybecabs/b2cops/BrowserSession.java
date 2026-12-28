package com.vybecabs.b2cops;

import com.vybecabs.TestIds;

import com.vybecabs.b2cops.pages.*;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.logging.*;
import java.util.logging.Level;
import java.nio.file.*;
import java.io.IOException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Reporter;
import org.testng.annotations.*;
import static org.testng.Assert.*;

@Listeners({ModuleOrder.class, com.vybecabs.ConsoleReasons.class})
public abstract class BrowserSession {
    private static final String TEST_PHONE = com.vybecabs.TestSettings.get("b2cops.phone");
    private static final String SITE = com.vybecabs.TestSettings.get("b2cops.url");
    // TestNG creates a separate instance for each class. The suite runs serially.
    protected static WebDriver driver;
    protected OperationsPage ops;

    @BeforeSuite(alwaysRun = true)
    public void startSuite() {
        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--window-size=1500,1000");
        if (Boolean.getBoolean("headless")) options.addArguments("--headless=new");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(90));
        LoginPage login = new LoginPage(driver, SITE);
        boolean ready = false;
        for (int attempt = 1; attempt <= 3 && !ready; attempt++) {
            driver.get(SITE);
            try {
                new WebDriverWait(driver, Duration.ofSeconds(30)).until(d ->
                    login.isFormPresent() || !d.findElements(
                        TestIds.prefix("sidebar-nav-")).isEmpty());
                ready = true;
            } catch (TimeoutException timeout) {
                Reporter.log("Application did not render on startup attempt " + attempt, true);
                saveStartupLogs(attempt);
            }
        }
        if (!ready) throw new TimeoutException("Application login did not render after three startup attempts");
        if (!login.isFormPresent()) {
            assertTrue(new DashboardPage(driver).isLoaded(), "Existing session did not reach dashboard");
            return;
        }
        authenticate();
    }

    private void saveStartupLogs(int attempt) {
        try {
            Path out = Path.of("target", "startup-browser.log");
            Files.createDirectories(out.getParent());
            StringBuilder message = new StringBuilder("Startup attempt " + attempt + "\n");
            for (var entry : driver.manage().logs().get(LogType.BROWSER))
                message.append(entry.getLevel()).append(" ").append(entry.getMessage()).append("\n");
            Files.writeString(out, message, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException | RuntimeException e) {
            Reporter.log("Could not save browser startup logs: " + e.getClass().getSimpleName(), true);
        }
    }

    private void authenticate() {
        String otp = com.vybecabs.TestSettings.get("otp");
        assertTrue(otp.matches("[0-9]{4}"), "Expected a four-digit test code");
        LoginPage login = new LoginPage(driver, SITE);
        new com.vybecabs.Controls(driver).inventory("b2cops-Login");
        login.requestCode(TEST_PHONE);
        DashboardPage dashboard = login.signIn(otp);
        assertTrue(dashboard.isLoaded(), "Login did not reach the operations dashboard");
        assertFalse(login.isFormPresent(), "Sign-in form still present");
    }

    @BeforeMethod
    public void prepareModule(java.lang.reflect.Method method) {
        String module = method.getDeclaringClass().getSimpleName();
        Reporter.log(module + " / " + method.getName(), true);
        // Observe the session in place. Navigation belongs to the test.
        LoginPage login = new LoginPage(driver, SITE);
        new WebDriverWait(driver, Duration.ofSeconds(45)).until(d -> login.isFormPresent() || !d.findElements(
                        TestIds.prefix("sidebar-nav-")).isEmpty());
        if (login.isFormPresent()) authenticate();
        ops = new OperationsPage(driver);
    }

    protected void check(String title) {
        assertEquals(ops.heading(title), title);
    }

    @AfterSuite(alwaysRun = true)
    public void closeSuite() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}




