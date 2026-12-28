package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class DriversTest extends PortalSession {
    @Test(priority=1060, groups="read")
    public void TC_DRIVERS_001_show() {
        page.open("drivers","Drivers");
        page.show("drivers-button-add-driver");
    }
    @Test(priority=1070, groups="read")
    public void TC_DRIVERS_002_options() {
        page.open("drivers","Drivers");
        page.options("drivers-select-sort-drivers","");
    }
    @Test(priority=1080, groups="read")
    public void TC_DRIVERS_003_options() {
        page.open("drivers","Drivers");
        page.options("drivers-select-company","");
    }
    @Test(priority=1090, groups="read")
    public void TC_DRIVERS_004_options() {
        page.open("drivers","Drivers");
        page.options("drivers-select-verification-state","VERIFICATION");
    }
    @Test(priority=1100, groups="read")
    public void TC_DRIVERS_005_options() {
        page.open("drivers","Drivers");
        page.options("drivers-select-live-status","LIVE STATUS");
    }
    @Test(priority=1110, groups="read")
    public void TC_DRIVERS_006_search() {
        page.open("drivers","Drivers");
        page.search("drivers-input-search-drivers");
    }
    @Test(priority=1054, groups="read")
    public void TC_DRIVERS_visibleControls() {
        page.open("drivers","Drivers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-Drivers");
    }
    @Test(priority=1055, groups="read")
    public void TC_DRIVERS_cancelRegistration() {
        page.open("drivers","Drivers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.dialog("drivers-button-add-driver","drivers-button-cancel","drivers-button-cancel","b2bops-AddDriver");
    }
    @Test(priority=1056, groups="read")
    public void TC_DRIVERS_nextAndPrevious() {
        page.open("drivers","Drivers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("drivers-pagination-l277-prev","drivers-pagination-l277-next");
    }
}

