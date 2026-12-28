package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class TripPlanningTest extends PortalSession {
    @Test(priority=1140, groups="read")
    public void TC_TRIPPLANNING_001_text() {
        page.open("requirements","Trip Planning");
        page.text("Ride requests");
    }
    @Test(priority=1150, groups="read")
    public void TC_TRIPPLANNING_002_dates() {
        page.open("requirements","Trip Planning");
        page.dates("requirements-requirements-list-input-plan-list-from","requirements-requirements-list-input-plan-list-to");
    }
    @Test(priority=1160, groups="read")
    public void TC_TRIPPLANNING_003_options() {
        page.open("requirements","Trip Planning");
        page.options("requirements-requirements-list-select-plan-list-direction","DIRECTION");
    }
    @Test(priority=1170, groups="read")
    public void TC_TRIPPLANNING_004_options() {
        page.open("requirements","Trip Planning");
        page.options("requirements-requirements-list-select-plan-list-sort","");
    }
    @Test(priority=1180, groups="read")
    public void TC_TRIPPLANNING_005_search() {
        page.open("requirements","Trip Planning");
        page.search("requirements-requirements-list-input-search-by-name-or-employee-code");
    }
    @Test(priority=1134, groups="read")
    public void TC_TRIPPLANNING_visibleControls() {
        page.open("requirements","Trip Planning");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-TripPlanning");
    }
    @Test(priority=1135, groups="read")
    public void TC_TRIPPLANNING_previewAssignment() {
        page.open("requirements","Trip Planning");
        new TripPlanner(driver).preview();
    }
    @Test(priority=1136, groups="read")
    public void TC_TRIPPLANNING_nextAndPrevious() {
        page.open("requirements","Trip Planning");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("requirements-requirements-list-pagination-l322-prev","requirements-requirements-list-pagination-l322-next");
    }
    @Test(priority=1141, groups="read")
    public void TC_PLAN_Morning() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-time-chip-MORNING","Morning");
    }
    @Test(priority=1142, groups="read")
    public void TC_PLAN_Afternoon() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-time-chip-AFTERNOON","Afternoon");
    }
    @Test(priority=1143, groups="read")
    public void TC_PLAN_Evening() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-time-chip-EVENING","Evening");
    }
    @Test(priority=1144, groups="read")
    public void TC_PLAN_Night() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-time-chip-NIGHT","Night");
    }
    @Test(priority=1145, groups="read")
    public void TC_PLAN_Notplannedyet() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-status-chip-REQUESTED","Not planned yet");
    }
    @Test(priority=1146, groups="read")
    public void TC_PLAN_Couldntbeplanned() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-status-chip-NOT_PLACED","Couldn't be planned");
    }
    @Test(priority=1147, groups="read")
    public void TC_PLAN_Planned() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-status-chip-PLANNED","Planned");
    }
    @Test(priority=1148, groups="read")
    public void TC_PLAN_Completed() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-status-chip-COMPLETED","Completed");
    }
    @Test(priority=1149, groups="read")
    public void TC_PLAN_Noshow() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-status-chip-NO_SHOW","No show");
    }
    @Test(priority=1151, groups="read")
    public void TC_PLAN_Cancelled() {
        page.open("requirements","Trip Planning");
        new com.vybecabs.Controls(driver).chip("requirements-status-chip-CANCELLED","Cancelled");
    }
}

