package com.vybecabs.b2cops.quickride;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class QuickRideOverviewTest extends BrowserSession {
    @Test(priority=270, groups = "read", description = "Quick Ride — Overview - Select Last 7 days")
    public void TC_QUICK_001() {
        ops.visit("/quick-ride");
        check("Quick Ride — Overview");
        assertEquals(ops.select("quick-ride-components-ist-range-filter-select-01", "Last 7 days"), "Last 7 days");
    }
    @Test(priority=264, groups="read")
    public void TC_QUICKRIDEOVERVIEW_visibleControls() {
        ops.visit("/quick-ride");
        check("Quick Ride — Overview");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-QuickRideOverview");
    }
}
