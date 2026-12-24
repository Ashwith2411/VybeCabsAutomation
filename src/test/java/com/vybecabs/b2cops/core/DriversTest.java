package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class DriversTest extends BrowserSession {
    @Test(priority=90, groups = "read", description = "Drivers - Select Verified")
    public void TC_DRIVERS_001() {
        ops.visit("/drivers");
        check("Drivers");
        assertEquals(ops.select("option=All verification states", "Verified"), "Verified");
    }

    @Test(priority=100, groups = "read", description = "Drivers - Search for a missing record and clear the search")
    public void TC_DRIVERS_002() {
        ops.visit("/drivers");
        check("Drivers");
        ops.searchAndClear("drivers", "No drivers match your filters.");
    }

    @Test(priority=110, groups = "read", description = "Drivers - Preview driver registration and go back")
    public void TC_DRIVERS_003() {
        ops.visit("/drivers");
        check("Drivers");
        ops.previewDriver();
        check("Driver Applications");
    }

    @Test(priority=120, groups = "read", description = "Drivers - Open application queue")
    public void TC_DRIVERS_004() {
        ops.visit("/drivers");
        check("Drivers");
        ops.click("drivers-drivers-page-button-02");
        check("Driver Applications");
    }

    @Test(priority=130, groups = "read", description = "Drivers - Open the first record, verify its panel and close it")
    public void TC_DRIVERS_005() {
        ops.visit("/drivers");
        check("Drivers");
        ops.inspectRecord("components-reveal-contact-button-01");
    }

    @Test(priority=140, groups = "read", description = "Drivers - Advance one page and verify the original first row on return")
    public void TC_DRIVERS_006() {
        ops.visit("/drivers");
        check("Drivers");
        ops.turnPageAndReturn();
    }
    @Test(priority=84, groups="read")
    public void TC_DRIVERS_visibleControls() {
        ops.visit("/drivers");
        check("Drivers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Drivers");
    }
    @Test(priority=85, groups="read")
    public void TC_DRIVERS_driverForm() {
        ops.visit("/drivers");
        check("Drivers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.dialog("drivers-drivers-page-button-01","drivers-driver-manual-onboard-page-button-03","drivers-driver-manual-onboard-page-button-04","b2cops-AddDriver");
    }
    @Test(priority=86, groups="read")
    public void TC_DRIVERS_nextAndPrevious() {
        ops.visit("/drivers");
        check("Drivers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("pagination-prev","pagination-next");
    }
}
