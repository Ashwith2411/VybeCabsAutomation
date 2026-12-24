package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class CouponsTest extends BrowserSession {
    @Test(priority=170, groups = "read", description = "Coupons - Select Inactive")
    public void TC_COUPONS_001() {
        ops.visit("/coupons");
        check("Coupons");
        assertEquals(ops.select("coupons-coupons-page-select-01", "Inactive"), "Inactive");
    }

    @Test(priority=180, groups = "read", description = "Coupons - Search for a missing record and clear the search")
    public void TC_COUPONS_002() {
        ops.visit("/coupons");
        check("Coupons");
        ops.searchAndClear("coupons-coupons-page-input-01", "No coupons match your filters.");
    }

    @Test(priority=190, groups = "read", description = "Coupons - Discard and reopen coupon editor")
    public void TC_COUPONS_003() {
        ops.visit("/coupons");
        check("Coupons");
        ops.cancelCoupon();
    }
    @Test(priority=164, groups="read")
    public void TC_COUPONS_visibleControls() {
        ops.visit("/coupons");
        check("Coupons");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Coupons");
    }
    @Test(priority=165, groups="read")
    public void TC_COUPONS_editorFields() {
        ops.visit("/coupons");
        check("Coupons");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.dialog("coupons-coupons-page-button-01","coupons-coupon-editor-input-01","modal-close","b2cops-CouponEditor");
    }
    @Test(priority=166, groups="read")
    public void TC_COUPONS_nextAndPrevious() {
        ops.visit("/coupons");
        check("Coupons");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("pagination-prev","pagination-next");
    }
}
