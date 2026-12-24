package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class LiveOperationsTest extends PortalSession {
    @Test(priority=1230, groups="read")
    public void TC_LIVEOPERATIONS_001_text() {
        page.open("live-operations","Live Operations");
        page.text("reporting GPS");
    }
    @Test(priority=1224, groups="read")
    public void TC_LIVEOPERATIONS_visibleControls() {
        page.open("live-operations","Live Operations");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2bops-LiveOperations");
    }
}

