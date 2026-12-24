package com.vybecabs.b2cops.ets;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class SubscriptionsTest extends BrowserSession {
    @Test(priority=370, groups = "read", description = "Subscriptions - Select Shared")
    public void TC_SUBSCRIPTIONS_001() {
        ops.visit("/ets");
        check("Subscriptions");
        assertEquals(ops.select("ets-ets-page-select-01", "Shared"), "Shared");
    }

    @Test(priority=380, groups = "read", description = "Subscriptions - Open pending requests")
    public void TC_SUBSCRIPTIONS_002() {
        ops.visit("/ets");
        check("Subscriptions");
        ops.click("ets-ets-page-button-01");
        check("ETS Requests");
    }

    @Test(priority=390, groups = "read", description = "Subscriptions - Open subscription details and return")
    public void TC_SUBSCRIPTIONS_003() {
        ops.visit("/ets");
        check("Subscriptions");
        ops.openSubscription();
        ops.click("ets-ets-subscription-page-button-01");
        check("Subscriptions");
    }
    @Test(priority=364, groups="read")
    public void TC_SUBSCRIPTIONS_visibleControls() {
        ops.visit("/ets");
        check("Subscriptions");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Subscriptions");
    }
}

