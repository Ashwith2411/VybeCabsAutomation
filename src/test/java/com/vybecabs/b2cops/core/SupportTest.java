package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class SupportTest extends BrowserSession {
    @Test(priority=220, groups = "read", description = "Support - Select Resolved")
    public void TC_SUPPORT_001() {
        ops.visit("/support");
        check("Support");
        assertEquals(ops.select("support-support-tickets-page-select-01", "Resolved"), "Resolved");
    }

    @Test(priority=230, groups = "read", description = "Support - Select Urgent")
    public void TC_SUPPORT_002() {
        ops.visit("/support");
        check("Support");
        ops.select("support-support-tickets-page-select-01", "Any status");
        assertEquals(ops.select("support-support-tickets-page-select-02", "Urgent"), "Urgent");
    }

    @Test(priority=240, groups = "read", description = "Support - Open the first record, verify its panel and close it")
    public void TC_SUPPORT_003() {
        ops.visit("/support");
        check("Support");
        ops.select("support-support-tickets-page-select-01", "Any status");
        ops.select("support-support-tickets-page-select-02", "Any priority");
        ops.inspectRecord("support-ticket-detail-button-05");
    }
    @Test(priority=214, groups="read")
    public void TC_SUPPORT_visibleControls() {
        ops.visit("/support");
        check("Support");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Support");
    }
}

