package com.vybecabs.b2bops;

import org.testng.annotations.Test;

public class LogoutTest extends PortalSession {
    @Test(priority=1350, groups="read")
    public void TC_LOGOUT_001_signOut() {
        page.signOut();
    }
}

