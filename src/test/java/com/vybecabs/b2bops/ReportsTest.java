package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class ReportsTest extends PortalSession {
    @Test(priority=1280, groups="read")
    public void TC_REPORTS_001_text() {
        page.open("reports","Reports");
        page.text("Executive Dashboard");
    }
    @Test(priority=1290, groups="read")
    public void TC_REPORTS_002_text() {
        page.open("reports","Reports");
        page.text("Daily Trip Summary");
    }
    @Test(priority=1300, groups="read")
    public void TC_REPORTS_003_show() {
        page.open("reports","Reports");
        page.show("reports-report-card-button-open");
    }
    @Test(priority=1274, groups="read")
    public void TC_REPORTS_visibleControls() {
        page.open("reports","Reports");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-Reports");
    }
    @Test(priority=1275, groups="read")
    public void TC_REPORTS_openAllReports() {
        page.open("reports","Reports");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.reports("reports-report-card-button-open","reports-report-detail-modal-modal-l15-close","reports-real-report-view-input-l176","reports-real-report-view-input-l180","b2bops-Report");
    }
}

