package com.vybecabs.b2cops.core;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class RidersTest extends BrowserSession {
    @Test(priority=50, groups = "read", description = "Riders - Select Name A to Z")
    public void TC_RIDERS_001() {
        ops.visit("/riders");
        check("Riders");
        assertEquals(ops.select("riders-riders-page-select-01", "Name A to Z"), "Name A to Z");
    }

    @Test(priority=60, groups = "read", description = "Riders - Search for a missing record and clear the search")
    public void TC_RIDERS_002() {
        ops.visit("/riders");
        check("Riders");
        ops.searchAndClear("riders-riders-page-input-01", "No riders match your search.");
    }

    @Test(priority=70, groups = "read", description = "Riders - Open the first record, verify its panel and close it")
    public void TC_RIDERS_003() {
        ops.visit("/riders");
        check("Riders");
        ops.inspectRecord("components-reveal-contact-button-01");
    }

    @Test(priority=80, groups = "read", description = "Riders - Advance one page and verify the original first row on return")
    public void TC_RIDERS_004() {
        ops.visit("/riders");
        check("Riders");
        ops.turnPageAndReturn();
    }
    @Test(priority=44, groups="read")
    public void TC_RIDERS_visibleControls() {
        ops.visit("/riders");
        check("Riders");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-Riders");
    }
    @Test(priority=45, groups="read")
    public void TC_RIDERS_nextAndPrevious() {
        ops.visit("/riders");
        check("Riders");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.pages("pagination-prev","pagination-next");
    }
}
