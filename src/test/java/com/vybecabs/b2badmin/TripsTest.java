package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class TripsTest extends PortalSession {
    @Test(priority=2140, groups="read")
    public void TC_TRIPS_001_options() {
        page.open("trips","Trips");
        page.options("trips-status-select","STATUS");
    }
    @Test(priority=2150, groups="read")
    public void TC_TRIPS_002_dates() {
        page.open("trips","Trips");
        page.dates("trips-from-input","trips-to-input");
    }
    @Test(priority=2160, groups="read")
    public void TC_TRIPS_003_search() {
        page.open("trips","Trips");
        page.search("trips-search-input");
    }
    @Test(priority=2134, groups="read")
    public void TC_TRIPS_visibleControls() {
        page.open("trips","Trips");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2badmin-Trips");
    }
    @Test(priority=2135, groups="read")
    public void TC_TRIPS_nextAndPrevious() {
        page.open("trips","Trips");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("trips-pagination-prev","trips-pagination-next");
    }
    @Test(priority=2136, groups="read")
    public void TC_Trips_help() {
        page.open("trips","Trips");
        new com.vybecabs.Controls(driver).expandAndRestore(com.vybecabs.TestIds.exact("how-it-works-toggle"));
    }
    @Test(priority=2141, groups="read")
    public void TC_TRIPS_openCloseDetails() {
        page.open("trips","Trips");
        new com.vybecabs.Controls(driver).expandAndRestore(com.vybecabs.TestIds.prefix("trip-row-expand-"));
    }
}

