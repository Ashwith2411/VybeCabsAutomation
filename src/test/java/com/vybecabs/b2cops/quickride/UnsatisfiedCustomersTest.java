package com.vybecabs.b2cops.quickride;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class UnsatisfiedCustomersTest extends BrowserSession {
    @Test(priority=280, groups = "read", description = "Quick Ride — Unsatisfied Customers - Select No driver found")
    public void TC_UNSATISFIED_001() {
        ops.visit("/quick-ride/unsatisfied");
        check("Quick Ride — Unsatisfied Customers");
        assertEquals(ops.select("quick-ride-quick-ride-unsatisfied-page-select-01", "No driver found"), "No driver found");
        assertTrue(ops.contains("Unsatisfied rides"));
    }
    @Test(priority=274, groups="read")
    public void TC_UNSATISFIEDCUSTOMERS_visibleControls() {
        ops.visit("/quick-ride/unsatisfied");
        check("Quick Ride — Unsatisfied Customers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-UnsatisfiedCustomers");
    }
}
