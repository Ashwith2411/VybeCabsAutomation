package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class LiveTrackingTest extends PortalSession {
    @Test(priority=2170, groups="read")
    public void TC_LIVETRACKING_001_show() {
        page.open("live-tracking","");
        page.show("live-map-pick-all-running-button");
        page.show("live-map-pick-clear-button");
    }
    @Test(priority=2180, groups="read")
    public void TC_LIVETRACKING_002_tabs() {
        page.open("live-tracking","");
        page.tabs("live-filter-chip-","live-filter-chip-all");
    }
    @Test(priority=2190, groups="read")
    public void TC_LIVETRACKING_003_click() {
        page.open("live-tracking","");
        page.click("live-tab-alerts"); page.show("live-tab-trips");
    }
    @Test(priority=2200, groups="read")
    public void TC_LIVETRACKING_004_click() {
        page.open("live-tracking","");
        page.click("live-tab-trips"); page.show("live-trip-search-input");
    }
    @Test(priority=2164, groups="read")
    public void TC_LIVETRACKING_visibleControls() {
        page.open("live-tracking","");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2badmin-LiveTracking");
    }
}

