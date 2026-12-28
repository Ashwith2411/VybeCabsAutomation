package com.vybecabs.b2cops.pages;

import com.vybecabs.TestIds;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public final class DashboardPage {
    private static final By COMPANY_HEALTH = TestIds.exact("home-home-page-button-01");
    // Check the sidebar is present alongside the health control.
    private static final By SIDEBAR =
            TestIds.prefix("sidebar-nav-");

    private final WebDriver driver;

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isHomeVisible() {
        return driver.findElements(COMPANY_HEALTH).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean isLoaded() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(60)).until(and(
                    visibilityOfElementLocated(COMPANY_HEALTH),
                    visibilityOfElementLocated(SIDEBAR)));
        } catch (TimeoutException timeout) {
            return false;
        }
    }
}


