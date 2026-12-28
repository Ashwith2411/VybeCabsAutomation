package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class TripsTest extends PortalSession {
    @Test(priority=1190, groups="read")
    public void TC_TRIPS_001_dates() {
        page.open("trips","Trips");
        page.dates("trips-input-sort-trips","trips-input-sort-trips-2");
    }
    @Test(priority=1200, groups="read")
    public void TC_TRIPS_002_options() {
        page.open("trips","Trips");
        page.options("trips-select-filter-by-status","STATUS");
    }
    @Test(priority=1210, groups="read")
    public void TC_TRIPS_003_options() {
        page.open("trips","Trips");
        page.options("trips-select-sort-trips","");
    }
    @Test(priority=1220, groups="read")
    public void TC_TRIPS_004_search() {
        page.open("trips","Trips");
        page.search("trips-input-search-trips-by-trip-code-vehicle-regist");
    }
    @Test(priority=1184, groups="read")
    public void TC_TRIPS_visibleControls() {
        page.open("trips","Trips");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-Trips");
    }
    @Test(priority=1185, groups="read")
    public void TC_TRIPS_nextAndPrevious() {
        page.open("trips","Trips");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("trips-pagination-l149-prev","trips-pagination-l149-next");
    }
}

