package com.vybecabs.b2cops.quickride;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class QuickRideRevenueTest extends BrowserSession {
    @Test(priority=310, groups = "read", description = "Quick Ride — Revenue - Select Last 7 days")
    public void TC_QUICK_REVENUE_001() {
        ops.visit("/quick-ride/revenue");
        check("Quick Ride — Revenue");
        assertEquals(ops.select("components-period-select-select-01", "Last 7 days"), "Last 7 days");
    }
    @Test(priority=304, groups="read")
    public void TC_QUICKRIDEREVENUE_visibleControls() {
        ops.visit("/quick-ride/revenue");
        check("Quick Ride — Revenue");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-QuickRideRevenue");
    }
}
