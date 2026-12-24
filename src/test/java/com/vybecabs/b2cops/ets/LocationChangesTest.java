package com.vybecabs.b2cops.ets;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class LocationChangesTest extends BrowserSession {
    @Test(priority=440, groups = "read", description = "Location changes - View approved and rejected requests")
    public void TC_LOCATION_001() {
        ops.visit("/ets/location-changes");
        check("Location changes");
        ops.click("ets-location-changes-page-button-02");
        assertTrue(ops.contains("Approved and rejected\n"));
    }
    @Test(priority=434, groups="read")
    public void TC_LOCATIONCHANGES_visibleControls() {
        ops.visit("/ets/location-changes");
        check("Location changes");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-LocationChanges");
    }
}
