package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class HealthTest extends BrowserSession {
    @Test(priority=30, groups = "read", description = "Health - Select Last 7 days")
    public void TC_HEALTH_001() {
        ops.visit("/health");
        check("Health");
        assertEquals(ops.select("components-period-select-select-01", "Last 7 days"), "Last 7 days");
        assertTrue(ops.contains("RIDE REQUESTS"));
    }
    @Test(priority=24, groups="read")
    public void TC_HEALTH_visibleControls() {
        ops.visit("/health");
        check("Health");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Health");
    }
}
