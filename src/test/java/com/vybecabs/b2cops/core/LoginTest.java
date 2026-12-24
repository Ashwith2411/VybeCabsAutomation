package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;

public class LoginTest extends BrowserSession {
    @Test(priority=10, groups = "read", description = "Authenticated home survives reload")
    public void TC_LOGIN_001_signIn() {
        check("Vybe Cabs");
        driver.navigate().refresh();
        check("Vybe Cabs");
    }
}
