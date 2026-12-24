package com.vybecabs.b2cops.ets;

import com.vybecabs.b2cops.BrowserSession;
import java.time.LocalDate;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class PlanTripsTest extends BrowserSession {
    @Test(priority=400, groups = "read", description = "Plan trips - Select Home to office")
    public void TC_PLAN_001() {
        ops.visit("/ets/plan");
        check("Plan trips");
        assertEquals(ops.select("ets-plan-trips-page-select-02", "Home to office"), "Home to office");
        assertTrue(ops.contains("Trips on this day"));
    }

    @Test(priority=410, groups = "read", description = "Plan trips - Advance one day and return")
    public void TC_PLAN_002() {
        ops.visit("/ets/plan");
        check("Plan trips");
        LocalDate start = LocalDate.parse(ops.tripDate());
        String next = ops.changeDay("02", start.toString());
        assertEquals(LocalDate.parse(next), start.plusDays(1));
        assertEquals(ops.changeDay("01", next), start.toString());
    }
    @Test(priority=394, groups="read")
    public void TC_PLANTRIPS_visibleControls() {
        ops.visit("/ets/plan");
        check("Plan trips");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-PlanTrips");
    }
}
