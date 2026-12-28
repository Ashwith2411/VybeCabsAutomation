package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class DriversTest extends PortalSession {
    @Test(priority=2210, groups="read")
    public void TC_DRIVERS_001_options() {
        page.open("fleet","Drivers");
        page.options("fleet-sort-select","");
    }
    @Test(priority=2220, groups="read")
    public void TC_DRIVERS_002_options() {
        page.open("fleet","Drivers");
        page.options("fleet-verification-select","VERIFICATION");
    }
    @Test(priority=2230, groups="read")
    public void TC_DRIVERS_003_search() {
        page.open("fleet","Drivers");
        page.search("fleet-search-input");
    }
    @Test(priority=2204, groups="read")
    public void TC_DRIVERS_visibleControls() {
        page.open("fleet","Drivers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2badmin-Drivers");
    }
    @Test(priority=2205, groups="read")
    public void TC_DRIVERS_nextAndPrevious() {
        page.open("fleet","Drivers");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("fleet-pagination-prev","fleet-pagination-next");
    }
    @Test(priority=2206, groups="read")
    public void TC_Drivers_help() {
        page.open("fleet","Drivers");
        new com.vybecabs.Controls(driver).expandAndRestore(com.vybecabs.TestIds.exact("how-it-works-toggle"));
    }
}

