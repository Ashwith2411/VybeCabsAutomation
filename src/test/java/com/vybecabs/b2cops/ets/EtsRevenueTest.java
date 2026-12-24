package com.vybecabs.b2cops.ets;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class EtsRevenueTest extends BrowserSession {
    @Test(priority=450, groups = "read", description = "B2C ETS Revenue - Select Premium")
    public void TC_ETS_REVENUE_001() {
        ops.visit("/ets/revenue");
        check("B2C ETS Revenue");
        assertEquals(ops.select("ets-ets-revenue-page-select-01", "Premium"), "Premium");
    }
    @Test(priority=444, groups="read")
    public void TC_ETSREVENUE_visibleControls() {
        ops.visit("/ets/revenue");
        check("B2C ETS Revenue");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-EtsRevenue");
    }
}
