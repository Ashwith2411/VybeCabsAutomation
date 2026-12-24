package com.vybecabs.b2cops.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public final class DashboardPage {
    private static final By COMPANY_HEALTH = By.cssSelector("[data-testid='home-home-page-button-01']");
    // Sidebar links share a test ID. The destination identifies Health.
    private static final By HEALTH_LINK =
            By.cssSelector("a[data-testid='layout-sidebar-link-02'][href$='/health']");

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
                    visibilityOfElementLocated(HEALTH_LINK)));
        } catch (TimeoutException timeout) {
            return false;
        }
    }
}


