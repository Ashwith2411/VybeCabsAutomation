package com.vybecabs.b2badmin;

import org.testng.annotations.Test;

public class LogoutTest extends PortalSession {
    @Test(priority=2290, groups="read")
    public void TC_LOGOUT_001_signOut() {
        page.signOut();
    }
}

