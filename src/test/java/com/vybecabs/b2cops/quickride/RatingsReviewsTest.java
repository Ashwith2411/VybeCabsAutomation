package com.vybecabs.b2cops.quickride;

import com.vybecabs.b2cops.BrowserSession;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class RatingsReviewsTest extends BrowserSession {
    @Test(priority=300, groups = "read", description = "Quick Ride — Ratings & Reviews - Select Low (1 to 2 stars)")
    public void TC_RATINGS_001() {
        ops.visit("/quick-ride/ratings");
        check("Quick Ride — Ratings & Reviews");
        assertEquals(ops.select("quick-ride-ratings-tab-select-02", "Low (1 to 2 stars)"), "Low (1 to 2 stars)");
        assertTrue(ops.contains("Ratings at a glance"));
    }
    @Test(priority=294, groups="read")
    public void TC_RATINGSREVIEWS_visibleControls() {
        ops.visit("/quick-ride/ratings");
        check("Quick Ride — Ratings & Reviews");
        com.vybecabs.Controls ui = new com.vybecabs.Controls(driver);
        ui.inventory("b2cops-RatingsReviews");
    }
}
