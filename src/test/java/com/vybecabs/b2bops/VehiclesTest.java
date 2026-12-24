package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class VehiclesTest extends PortalSession {
    @Test(priority=1260, groups="read")
    public void TC_VEHICLES_001_options() {
        page.open("vehicles","Vehicles");
        page.options("vehicles-select-vehicle-type","TYPE");
    }
    @Test(priority=1270, groups="read")
    public void TC_VEHICLES_002_search() {
        page.open("vehicles","Vehicles");
        page.search("vehicles-input-search-vehicles");
    }
    @Test(priority=1254, groups="read")
    public void TC_VEHICLES_visibleControls() {
        page.open("vehicles","Vehicles");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-Vehicles");
    }
    @Test(priority=1255, groups="read")
    public void TC_VEHICLES_nextAndPrevious() {
        page.open("vehicles","Vehicles");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("vehicles-pagination-l207-prev","vehicles-pagination-l207-next");
    }
}

