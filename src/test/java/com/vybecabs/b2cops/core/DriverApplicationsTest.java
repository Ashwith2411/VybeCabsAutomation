package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;

public class DriverApplicationsTest extends BrowserSession {
    @Test(priority=150, groups = "read", description = "Driver Applications - Return to all drivers")
    public void TC_APPLICATIONS_001() {
        ops.visit("/drivers/applications");
        check("Driver Applications");
        ops.click("drivers-driver-applications-page-button-02");
        check("Drivers");
    }

    @Test(priority=160, groups = "read", description = "Driver Applications - Inspect an application and return without a decision")
    public void TC_APPLICATIONS_002() {
        ops.visit("/drivers/applications");
        check("Driver Applications");
        ops.click("drivers-driver-applications-page-button-04");
        ops.click("drivers-driver-application-review-page-button-02");
        check("Driver Applications");
    }
    @Test(priority=144, groups="read")
    public void TC_DRIVERAPPLICATIONS_visibleControls() {
        ops.visit("/drivers/applications");
        check("Driver Applications");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-DriverApplications");
    }
}
