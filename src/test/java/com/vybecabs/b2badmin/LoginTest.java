package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class LoginTest extends PortalSession {
    @Test(priority=2010, groups="read")
    public void TC_LOGIN_001_authenticated() {
        page.authenticated();
    }
}

