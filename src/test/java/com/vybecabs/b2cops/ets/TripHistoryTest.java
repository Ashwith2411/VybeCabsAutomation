package com.vybecabs.b2cops.ets;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class TripHistoryTest extends BrowserSession {
    @Test(priority=420, groups = "read", description = "Trip history - Select Premium")
    public void TC_HISTORY_001() {
        ops.visit("/ets/history");
        check("Trip history");
        assertEquals(ops.select("option=All plans", "Premium"), "Premium");
    }
    @Test(priority=414, groups="read")
    public void TC_TRIPHISTORY_visibleControls() {
        ops.visit("/ets/history");
        check("Trip history");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-TripHistory");
    }
}
