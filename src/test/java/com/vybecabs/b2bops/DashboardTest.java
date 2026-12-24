package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class DashboardTest extends PortalSession {
    @Test(priority=1020, groups="read")
    public void TC_DASHBOARD_001_show() {
        page.open("dashboard","Overview");
        page.show("clients-client-card-button-l8");
    }
    @Test(priority=1014, groups="read")
    public void TC_DASHBOARD_visibleControls() {
        page.open("dashboard","Overview");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-Dashboard");
    }
}

