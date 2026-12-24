package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class LiveSosTest extends BrowserSession {
    @Test(priority=250, groups = "read", description = "Live & SOS - Select Resolved")
    public void TC_SOS_001() {
        ops.visit("/sos");
        check("Live & SOS");
        assertEquals(ops.select("sos-sos-page-select-01", "Resolved"), "Resolved");
    }

    @Test(priority=260, groups = "read", description = "Live & SOS - Select B2C commute")
    public void TC_SOS_002() {
        ops.visit("/sos");
        check("Live & SOS");
        assertEquals(ops.select("sos-sos-page-select-02", "B2C commute"), "B2C commute");
    }
    @Test(priority=244, groups="read")
    public void TC_LIVESOS_visibleControls() {
        ops.visit("/sos");
        check("Live & SOS");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-LiveSos");
    }
}
