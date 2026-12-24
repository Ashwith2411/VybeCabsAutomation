package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;

public class HomeTest extends BrowserSession {
    @Test(priority=20, groups = "read", description = "Vybe Cabs - Open company health")
    public void TC_HOME_001() {
        ops.visit("/");
        check("Vybe Cabs");
        ops.click("home-home-page-button-01");
        check("Health");
    }
    @Test(priority=14, groups="read")
    public void TC_HOME_visibleControls() {
        ops.visit("/");
        check("Vybe Cabs");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Home");
    }
}
