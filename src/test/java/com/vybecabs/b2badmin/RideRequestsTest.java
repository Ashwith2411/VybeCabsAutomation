package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class RideRequestsTest extends PortalSession {
    @Test(priority=2090, groups="read")
    public void TC_RIDEREQUESTS_001_show() {
        page.open("data-imports","Ride requests");
        page.show("requests-add-toggle-button");
    }
    @Test(priority=2100, groups="read")
    public void TC_RIDEREQUESTS_002_show() {
        page.open("data-imports","Ride requests");
        page.show("requests-upload-excel-button");
    }
    @Test(priority=2110, groups="read")
    public void TC_RIDEREQUESTS_003_dates() {
        page.open("data-imports","Ride requests");
        page.dates("requests-filter-from-input","requests-filter-to-input");
    }
    @Test(priority=2130, groups="read")
    public void TC_RIDEREQUESTS_004_tabs() {
        page.open("data-imports","Ride requests");
        page.click("requests-status-chip-requested");
        new com.vybecabs.Controls(driver).clearFilters();
    }
    @Test(priority=2120, groups="read")
    public void TC_RIDEREQUESTS_005_search() {
        page.open("data-imports","Ride requests");
        page.search("requests-filter-search-input");
    }
    @Test(priority=2084, groups="read")
    public void TC_RIDEREQUESTS_visibleControls() {
        page.open("data-imports","Ride requests");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2badmin-RideRequests");
    }
    @Test(priority=2085, groups="read")
    public void TC_RIDEREQUESTS_cancelNewRequest() {
        page.open("data-imports","Ride requests");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.dialog("requests-add-toggle-button","requests-add-employee-select","requests-add-close-button","b2badmin-RequestForm");
    }
    @Test(priority=2086, groups="read")
    public void TC_RIDEREQUESTS_uploadTemplate() {
        page.open("data-imports","Ride requests");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.dialog("requests-upload-excel-button","requests-upload-template-link","requests-upload-modal-close","b2badmin-RequestUpload");
    }
    @Test(priority=2087, groups="read")
    public void TC_RIDEREQUESTS_latestFirst() {
        page.open("data-imports","Ride requests");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.toggle("requests-filter-newest-checkbox");
    }
    @Test(priority=2088, groups="read")
    public void TC_RIDEREQUESTS_nextAndPrevious() {
        page.open("data-imports","Ride requests");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("requests-pagination-prev","requests-pagination-next");
    }
    @Test(priority=2111, groups="read")
    public void TC_REQUEST_Requested() {
        page.open("data-imports","Ride requests");
        new com.vybecabs.Controls(driver).chip("requests-status-chip-requested","Requested");
    }
    @Test(priority=2112, groups="read")
    public void TC_REQUEST_Notplannedyet() {
        page.open("data-imports","Ride requests");
        new com.vybecabs.Controls(driver).chip("requests-status-chip-not-placed","Not planned yet");
    }
    @Test(priority=2113, groups="read")
    public void TC_REQUEST_Planned() {
        page.open("data-imports","Ride requests");
        new com.vybecabs.Controls(driver).chip("requests-status-chip-planned","Planned");
    }
    @Test(priority=2114, groups="read")
    public void TC_REQUEST_Completed() {
        page.open("data-imports","Ride requests");
        new com.vybecabs.Controls(driver).chip("requests-status-chip-completed","Completed");
    }
    @Test(priority=2115, groups="read")
    public void TC_REQUEST_Noshow() {
        page.open("data-imports","Ride requests");
        new com.vybecabs.Controls(driver).chip("requests-status-chip-no-show","No show");
    }
    @Test(priority=2116, groups="read")
    public void TC_REQUEST_Cancelled() {
        page.open("data-imports","Ride requests");
        new com.vybecabs.Controls(driver).chip("requests-status-chip-cancelled","Cancelled");
    }
}

