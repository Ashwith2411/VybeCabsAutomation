package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class DriverApplicationsTest extends PortalSession {
    @Test(priority=1120, groups="read")
    public void TC_DRIVERAPPLICATIONS_001_show() {
        page.open("drivers-applications","Driver applications");
        page.show("drivers-button-all-drivers");
    }
    @Test(priority=1130, groups="read")
    public void TC_DRIVERAPPLICATIONS_002_text() {
        page.open("drivers-applications","Driver applications");
        page.text("waiting for review");
    }
    @Test(priority=1114, groups="read")
    public void TC_DRIVERAPPLICATIONS_visibleControls() {
        page.open("drivers-applications","Driver applications");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-DriverApplications");
    }
}

