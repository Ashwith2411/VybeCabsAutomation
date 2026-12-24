package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class SafetyTest extends PortalSession {
    @Test(priority=2240, groups="read")
    public void TC_SAFETY_001_dates() {
        page.open("safety","Safety Overview");
        page.dates("safety-from-input","safety-to-input");
    }
    @Test(priority=2250, groups="read")
    public void TC_SAFETY_002_show() {
        page.open("safety","Safety Overview");
        page.show("safety-run-button");
    }
    @Test(priority=2234, groups="read")
    public void TC_SAFETY_visibleControls() {
        page.open("safety","Safety Overview");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2badmin-Safety");
    }
    @Test(priority=2235, groups="read")
    public void TC_SAFETY_incidentsAndRisk() {
        page.open("safety","Safety Overview");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.click("safety-tab-incidents");
        ui.inventory("b2badmin-Incidents");
        ui.click("safety-tab-risk");
        ui.ready("safety-run-button");
    }
}

