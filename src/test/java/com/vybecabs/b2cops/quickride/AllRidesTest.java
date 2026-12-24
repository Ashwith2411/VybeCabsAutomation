package com.vybecabs.b2cops.quickride;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class AllRidesTest extends BrowserSession {
    @Test(priority=320, groups = "read", description = "Rides - Select Cancelled")
    public void TC_RIDES_001() {
        ops.visit("/rides");
        check("Rides");
        assertEquals(ops.select("rides-rides-page-select-01", "Cancelled"), "Cancelled");
    }

    @Test(priority=330, groups = "read", description = "Rides - Select Cash")
    public void TC_RIDES_002() {
        ops.visit("/rides");
        check("Rides");
        ops.select("rides-rides-page-select-01", "All statuses");
        assertEquals(ops.select("rides-rides-page-select-04", "Cash"), "Cash");
    }

    @Test(priority=340, groups = "read", description = "Rides - Return to Quick Ride overview")
    public void TC_RIDES_003() {
        ops.visit("/rides");
        check("Rides");
        ops.click("rides-rides-page-button-01");
        check("Quick Ride — Overview");
    }

    @Test(priority=350, groups = "read", description = "Rides - Open the first record, verify its panel and close it")
    public void TC_RIDES_004() {
        ops.visit("/rides");
        check("Rides");
        ops.inspectRecord("modal-close");
    }
    @Test(priority=314, groups="read")
    public void TC_ALLRIDES_visibleControls() {
        ops.visit("/rides");
        check("Rides");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-AllRides");
    }
}

