package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class SafetyTest extends PortalSession {
    @Test(priority=1310, groups="read")
    public void TC_SAFETY_001_dates() {
        page.open("safety","Safety & SOS");
        page.dates("safety-input-from-date","safety-input-to-date");
    }
    @Test(priority=1320, groups="read")
    public void TC_SAFETY_002_text() {
        page.open("safety","Safety & SOS");
        page.text("Coverage rating");
    }
    @Test(priority=1330, groups="read")
    public void TC_SAFETY_003_click() {
        page.open("safety","Safety & SOS");
        page.click("safety-button-sos-incidents"); page.text("SOS");
    }
    @Test(priority=1340, groups="read")
    public void TC_SAFETY_004_click() {
        page.open("safety","Safety & SOS");
        page.click("safety-button-escort-coverage"); page.text("Escort coverage");
    }
    @Test(priority=1304, groups="read")
    public void TC_SAFETY_visibleControls() {
        page.open("safety","Safety & SOS");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-Safety");
    }
}

