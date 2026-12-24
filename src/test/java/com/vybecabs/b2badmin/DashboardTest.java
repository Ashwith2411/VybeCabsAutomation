package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class DashboardTest extends PortalSession {
    @Test(priority=2020, groups="read")
    public void TC_DASHBOARD_001_text() {
        page.open("dashboard","Overview");
        page.text("Employee transportation overview for ashwith.");
    }
    @Test(priority=2030, groups="read")
    public void TC_DASHBOARD_002_tabs() {
        page.open("dashboard","Overview");
        page.tabs("dashboard-date-range-preset-","dashboard-date-range-preset-today");
    }
    @Test(priority=2040, groups="read")
    public void TC_DASHBOARD_003_dates() {
        page.open("dashboard","Overview");
        page.dates("report-from-input","report-to-input");
    }
    @Test(priority=2014, groups="read")
    public void TC_DASHBOARD_visibleControls() {
        page.open("dashboard","Overview");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2badmin-Dashboard");
    }
}

