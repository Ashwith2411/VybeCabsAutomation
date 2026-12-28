package com.vybecabs.b2cops.pages;

import com.vybecabs.TestIds;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public final class LoginPage {
    private static final By PHONE = TestIds.exact("login-phone-input");
    private static final By SEND_CODE = TestIds.exact("login-login-page-button-01");
    private static final By CODE = TestIds.exact("login-otp-input");
    private static final By SIGN_IN = TestIds.exact("login-login-page-button-02");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String site;

    public LoginPage(WebDriver driver, String site) {
        this.driver = driver;
        this.site = site;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(60));
    }

    public void open() {
        driver.get(site);
        wait.until(visibilityOfElementLocated(SEND_CODE));
    }

    public void requestCode(String number) {
        enter(PHONE, number);
        wait.until(elementToBeClickable(SEND_CODE)).click();
        wait.withMessage("B2C login requires data-testid=login-otp-input").until(elementToBeClickable(CODE));
    }

    public DashboardPage signIn(String otp) {
        enter(CODE, otp);
        wait.until(elementToBeClickable(SIGN_IN)).click();
        return new DashboardPage(driver);
    }

    public boolean isFormPresent() {
        return !driver.findElements(SEND_CODE).isEmpty() || !driver.findElements(SIGN_IN).isEmpty();
    }

    private void enter(By locator, String value) {
        WebElement field = wait.withMessage("B2C login requires "+locator+" on the input").until(elementToBeClickable(locator));
        if (!driver.getCurrentUrl().startsWith(site)) {
            throw new IllegalStateException("Unexpected login site");
        }
        field.clear();
        field.sendKeys(value);
    }
}

