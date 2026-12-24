package com.vybecabs.b2cops.ets;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class SkippedRidesTest extends BrowserSession {
    @Test(priority=430, groups = "read", description = "Skipped rides - Select Shared")
    public void TC_SKIPPED_001() {
        ops.visit("/ets/skipped");
        check("Skipped rides");
        assertEquals(ops.select("ets-skipped-rides-page-select-01", "Shared"), "Shared");
    }
    @Test(priority=424, groups="read")
    public void TC_SKIPPEDRIDES_visibleControls() {
        ops.visit("/ets/skipped");
        check("Skipped rides");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-SkippedRides");
    }
}
