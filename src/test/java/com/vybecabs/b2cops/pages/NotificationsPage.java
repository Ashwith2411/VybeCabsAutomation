package com.vybecabs.b2cops.pages;

import java.util.UUID;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public final class NotificationsPage extends OperationsPage {
    private final String title = "SELENIUM_QA_" + UUID.randomUUID();
    private final By row = By.xpath("//main//tr[td[1][normalize-space(.)='" + title + "']]");

    public NotificationsPage(WebDriver driver) {
        super(driver);
    }

    public String saveDraft() {
        ready(By.cssSelector("main input[placeholder='Weekend offer']")).sendKeys(title);
        ready(By.cssSelector("main textarea")).sendKeys("Automated QA draft. Do not send.");
        WebElement save = ready(id("notifications-notifications-page-button-01"));
        if (!save.getText().equals("Save as draft")) throw new IllegalStateException("Draft control changed");
        save.click();
        return title;
    }

    public boolean hasStatus(String status) {
        return wait.withMessage("Expected " + title + " in " + status).until(d -> {
            var rows = d.findElements(row);
            return rows.size() == 1 && rows.get(0).findElements(By.tagName("td")).stream()
                    .anyMatch(cell -> cell.getText().equalsIgnoreCase(status));
        });
    }

    public void cancelOwnDraft() {
        hasStatus("Draft");
        WebElement cancel = driver.findElement(row).findElement(id("notifications-notifications-page-button-05"));
        if (!cancel.getText().equals("Cancel")) throw new IllegalStateException("Unexpected draft action");
        cancel.click();
        WebElement confirm = ready(id("confirm-dialog-confirm"));
        WebElement dialog = confirm.findElement(By.xpath("./ancestor::*[@role='dialog' or self::dialog][1]"));
        if (!dialog.getText().contains(title) || !confirm.getText().equals("Cancel broadcast")) {
            throw new IllegalStateException("Cancellation does not match the current QA draft");
        }
        confirm.click();
        wait.until(invisibilityOf(confirm));
    }

    public boolean noDelivery() {
        var cells = driver.findElement(row).findElements(By.tagName("td"));
        return cells.subList(2, 5).stream().allMatch(cell -> cell.getText().matches("0|—|-"));
    }
}

