package com.vybecabs.b2cops.quickride;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class DriverBroadcastTest extends BrowserSession {
    @Test(priority=290, groups = "read", description = "Quick Ride — Driver Broadcast - Select Driver accepted")
    public void TC_BROADCAST_001() {
        ops.visit("/quick-ride/broadcast");
        check("Quick Ride — Driver Broadcast");
        assertEquals(ops.select("quick-ride-quick-ride-broadcast-page-select-02", "Driver accepted"), "Driver accepted");
        assertTrue(ops.contains("Ride requests"));
    }
    @Test(priority=284, groups="read")
    public void TC_DRIVERBROADCAST_visibleControls() {
        ops.visit("/quick-ride/broadcast");
        check("Quick Ride — Driver Broadcast");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-DriverBroadcast");
    }
}
