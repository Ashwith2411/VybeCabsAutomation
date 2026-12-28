package com.vybecabs.b2cops.pages;

import com.vybecabs.TestIds;

import java.util.UUID;
//import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public final class NotificationsPage extends OperationsPage {
    private final String title = "SELENIUM_QA_" + UUID.randomUUID();
    private WebElement ownDraft(){
        var rows = TestIds.rows(driver).stream().filter(r -> TestIds.cells(r).get(0).lines().anyMatch(title::equals)).toList();
        return rows.size()==1 ? rows.get(0) : null;
    }

    public NotificationsPage(WebDriver driver) {
        super(driver);
    }

    public void dismissOverlay() {
        // Never confirm an unknown action. Only use a visible close control.
        var close = driver.findElements(id("modal-close")).stream().filter(WebElement::isDisplayed).toList();
        if (close.size() == 1) {
            close.get(0).click();
            wait.until(invisibilityOf(close.get(0)));
        } else if (!driver.findElements(id("modal-dialog")).isEmpty()) {
            driver.navigate().refresh();
            ready(id("notifications-title-input"));
        }
    }

    public String saveDraft() {
        ready(id("notifications-title-input")).sendKeys(title);
        ready(id("notifications-message-input")).sendKeys("Automated QA draft. Do not send.");
        WebElement save = ready(id("notifications-notifications-page-button-01"));
        if (!save.getText().equals("Save as draft")) throw new IllegalStateException("Draft control changed");
        save.click();
        return title;
    }

    public boolean hasStatus(String status) {
        return wait.withMessage("Expected " + title + " in " + status).until(d -> {
            var row = ownDraft();
            return row != null && TestIds.cells(row).stream().anyMatch(status::equalsIgnoreCase);
        });
    }

    public void cancelOwnDraft() {
        hasStatus("Draft");
        wait.ignoring(org.openqa.selenium.ElementClickInterceptedException.class).until(d -> {
            WebElement row = ownDraft();
            if (row == null) return false;
            WebElement action = row.findElement(TestIds.prefix("notification-cancel-"));
            if (!action.getText().equals("Cancel")) throw new IllegalStateException("Unexpected draft action");
            action.click();
            return true;
        });
        WebElement confirm = ready(id("confirm-dialog-confirm"));
        WebElement dialog = ready(id("modal-dialog"));
        if (!dialog.getText().contains(title) || !confirm.getText().equals("Cancel broadcast")) {
            throw new IllegalStateException("Cancellation does not match the current QA draft");
        }
        confirm.click();
        wait.until(invisibilityOf(confirm));
    }

    public boolean noDelivery() {
        var cells = TestIds.cells(ownDraft());
        return cells.subList(2, 5).stream().allMatch(cell -> cell.matches("0|—|-"));
    }
}

