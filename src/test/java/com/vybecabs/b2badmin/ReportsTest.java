package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class ReportsTest extends PortalSession {
    @Test(priority=2260, groups="read")
    public void TC_REPORTS_001_show() {
        page.open("reports","Reports");
        page.show("report-card-view-01");
    }
    @Test(priority=2270, groups="read")
    public void TC_REPORTS_002_tabs() {
        page.open("reports","Reports");
        page.tabs("reports-tab-","reports-tab-all");
    }
    @Test(priority=2280, groups="read")
    public void TC_REPORTS_003_show() {
        page.open("reports","Reports");
        page.show("report-card-view-02");
    }
    @Test(priority=2254, groups="read")
    public void TC_REPORTS_visibleControls() {
        page.open("reports","Reports");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2badmin-Reports");
    }
    @Test(priority=2255, groups="read")
    public void TC_REPORTS_openAllReports() {
        page.open("reports","Reports");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.reports("report-card-view-","report-detail-modal-close","report-from-input","report-to-input","b2badmin-Report");
    }
}

