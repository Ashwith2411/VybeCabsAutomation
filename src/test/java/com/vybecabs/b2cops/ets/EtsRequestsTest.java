package com.vybecabs.b2cops.ets;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;

public class EtsRequestsTest extends BrowserSession {
    @Test(priority=360, groups = "read", description = "ETS Requests - Open subscriptions")
    public void TC_REQUESTS_001() {
        ops.visit("/ets/requests");
        check("ETS Requests");
        ops.click("ets-ets-requests-page-button-01");
        check("Subscriptions");
    }
    @Test(priority=354, groups="read")
    public void TC_ETSREQUESTS_visibleControls() {
        ops.visit("/ets/requests");
        check("ETS Requests");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-EtsRequests");
    }
}
