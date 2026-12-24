package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import com.vybecabs.b2cops.pages.NotificationsPage;
import org.testng.Reporter;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class NotificationsTest extends BrowserSession {
    @Test(priority=200, groups = "read", description = "Notifications - Select Draft")
    public void TC_NOTIFICATIONS_001() {
        ops.visit("/notifications");
        check("Notifications");
        assertEquals(ops.select("option=All statuses", "Draft"), "Draft");
        assertTrue(ops.contains("History"));
    }

    @Test(priority=210, groups = "draft", description = "Notifications - Save a draft, cancel it and verify after reload")
    public void TC_NOTIFICATIONS_002() {
        ops.visit("/notifications");
        check("Notifications");
        ops.select("option=All statuses", "All statuses");
        NotificationsPage drafts = new NotificationsPage(driver);
        String title = drafts.saveDraft();
        Reporter.log("QA draft " + title, true);
        assertTrue(drafts.hasStatus("Draft"));
        try {
            assertTrue(drafts.noDelivery(), "Draft shows delivery activity");
        } finally {
            drafts.cancelOwnDraft();
        }
        assertTrue(drafts.hasStatus("Canceled"));
        driver.navigate().refresh();
        check("Notifications");
        assertTrue(drafts.hasStatus("Canceled"));
        assertTrue(drafts.noDelivery());
    }
    @Test(priority=194, groups="read")
    public void TC_NOTIFICATIONS_visibleControls() {
        ops.visit("/notifications");
        check("Notifications");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Notifications");
    }
}

