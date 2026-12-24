package com.vybecabs.b2cops.pages;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class OperationsPage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;


    public OperationsPage(WebDriver driver) {
        this.driver = driver;

        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.ignoring(StaleElementReferenceException.class);
    }

    protected static By id(String key) {
        return By.cssSelector("[data-testid='" + key + "']");
    }

    protected WebElement ready(By by) {
        return wait.until(elementToBeClickable(by));
    }

    public void visit(String path) {
        URI current = URI.create(driver.getCurrentUrl());
        if (current.getPath().equals(path)) return;
        By link = By.cssSelector("a[data-testid='layout-sidebar-link-02'][href='" + path + "']");
        var visible = driver.findElements(link).stream().filter(WebElement::isDisplayed).findFirst();
        if (visible.isPresent()) {
            visible.get().click();
        } else {
            // Some product links only appear inside that product.
            driver.navigate().to(current.resolve(path).toString());
        }
        wait.until(d -> URI.create(d.getCurrentUrl()).getPath().equals(path));
    }

    public String heading(String expected) {
        By title = By.cssSelector("main h1");
        wait.until(d -> d.findElement(title).getText().equals(expected));
        loaded();
        return driver.findElement(title).getText();
    }

    public void loaded() {
        ready(By.xpath("//main//button[normalize-space(.)='Refresh']"));
        wait.until(invisibilityOfElementLocated(By.cssSelector("main [aria-busy='true']")));
    }

    public void click(String testId) {
        ready(id(testId)).click();
    }

    public String select(String key, String label) {
        By locator = key.startsWith("option=")
                ? By.xpath("//main//select[option[normalize-space(.)='" + key.substring(7) + "']]")
                : id(key);
        new Select(ready(locator)).selectByVisibleText(label);
        wait.until(d -> new Select(d.findElement(locator)).getFirstSelectedOption().getText().equals(label));
        loaded();
        return new Select(ready(locator)).getFirstSelectedOption().getText();
    }

    public boolean contains(String text) {
        return wait.until(d -> d.findElement(By.tagName("main")).getText().contains(text));
    }

    public void openSubscription() {
        WebElement open = ready(id("ets-ets-page-button-06"));
        String rider = open.findElement(By.xpath("./ancestor::tr/td[1]")).getText().lines()
                .filter(line -> !line.isBlank()).findFirst().orElseThrow().strip();
        open.click();
        ready(id("ets-ets-subscription-page-button-01"));
        wait.withMessage("Expected the selected subscription rider in the heading")
                .until(d -> d.findElement(By.cssSelector("main h1")).getText().strip().equalsIgnoreCase(rider));
    }

    public void searchAndClear(String key, String emptyText) {
        By box = key.equals("drivers") ? By.cssSelector("input[aria-label='Search drivers']") : id(key);
        if (key.equals("coupons-coupons-page-input-01")) {
            select("coupons-coupons-page-select-01", "All statuses");
        }
        if (key.equals("drivers")) {
            select("option=All verification states", "All verification states");
            select("option=Live: all", "Live: all");
        }
        By rows = By.cssSelector("main tbody tr");
        wait.until(visibilityOfElementLocated(rows));
        try {
            ready(box).sendKeys("SELENIUMQANOMATCHZX");
            contains(emptyText);
            wait.until(invisibilityOfElementLocated(rows));
        } finally {
            ready(box).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        }
        wait.until(visibilityOfElementLocated(rows));
    }

    public String tripDate() {
        return ready(id("ets-plan-trips-page-input-01")).getDomProperty("value");
    }

    public String changeDay(String button, String previous) {
        click("ets-plan-trips-page-button-" + button);
        wait.until(d -> !tripDate().equals(previous));
        return tripDate();
    }

    public void cancelCoupon() {
        click("coupons-coupons-page-button-01");
        String prefix = "coupons-coupon-editor-";
        ready(id(prefix + "input-01")).sendKeys("SELENIUM_QA_PREVIEW");
        ready(id(prefix + "input-02")).sendKeys("QAPREVIEW");
        new Select(ready(id(prefix + "select-01"))).selectByIndex(1);
        ready(id(prefix + "input-03")).sendKeys("1");
        click(prefix + "button-01");
        wait.until(invisibilityOfElementLocated(id(prefix + "input-01")));
        click("coupons-coupons-page-button-01");
        wait.until(d -> d.findElement(id(prefix + "input-02")).getDomProperty("value").isEmpty());
        click(prefix + "button-01");
    }

    public void previewDriver() {
        click("drivers-drivers-page-button-01");
        String prefix = "drivers-driver-manual-onboard-page-";
        ready(id(prefix + "input-02")).sendKeys("SELENIUM QA PREVIEW");
        new Select(ready(id(prefix + "select-01"))).selectByVisibleText("PAN card");
        contains("Bank details");
        click(prefix + "button-02");
    }

    private WebElement firstRow() {
        return ready(By.cssSelector("main tbody tr"));
    }

    public void turnPageAndReturn() {
        String original = firstRow().getText();
        click("pagination-next");
        wait.until(d -> !firstRow().getText().equals(original));
        loaded();
        click("pagination-prev");
        wait.until(d -> firstRow().getText().equals(original));
    }

    public void inspectRecord(String control) {
        firstRow().click();
        By dialog = By.cssSelector("[role='dialog'], dialog");
        wait.until(visibilityOfElementLocated(dialog));
        ready(id(control));
        if (control.equals("support-ticket-detail-button-05")) {
            click(control);
            wait.until(d -> d.findElements(id("modal-close")).size() > 1
                    || d.findElement(dialog).getText().contains("History"));
        }
        click("modal-close");
        if (driver.findElements(id("modal-close")).stream().anyMatch(WebElement::isDisplayed)) {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        }
        wait.until(invisibilityOfElementLocated(dialog));
    }
}




