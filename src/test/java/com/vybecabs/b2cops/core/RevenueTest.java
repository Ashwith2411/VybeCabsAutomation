package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class RevenueTest extends BrowserSession {
    @Test(priority=40, groups = "read", description = "Revenue - Select Last 90 days")
    public void TC_REVENUE_001() {
        ops.visit("/revenue");
        check("Revenue");
        assertEquals(ops.select("components-period-select-select-01", "Last 90 days"), "Last 90 days");
        assertTrue(ops.contains("SUBSCRIPTIONS"));
    }
    @Test(priority=34, groups="read")
    public void TC_REVENUE_visibleControls() {
        ops.visit("/revenue");
        check("Revenue");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Revenue");
    }
}
