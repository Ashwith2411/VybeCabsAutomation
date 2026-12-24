package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class LoginTest extends PortalSession {
    @Test(priority=1010, groups="read")
    public void TC_LOGIN_001_authenticated() {
        page.authenticated();
    }
}

