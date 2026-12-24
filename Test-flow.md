# Vybe Cabs • Web test flow

Start at **src/test/java → com.vybecabs.b2cops → BrowserSession.java**. Run the whole project with Run As → TestNG Test, or select any module class to run it alone. The same login setup runs in either case.

1. **Sign in once** — @BeforeSuite opens Chrome, enters the configured test number, requests a code, submits the configured OTP and checks the signed-in dashboard.
2. **Start a module** — @BeforeMethod checks the signed-in session in place. OperationsPage.visit follows the path shown below. The test checks the destination and page heading before interacting with controls.
3. **Complete that module** — TestNG runs the class methods in ascending priority. Cases on the same page retain their session without refreshing. If a case navigated away, the next case returns to its module. An expired session triggers login again.
4. **Continue in sequence** — ModuleOrder sorts the selected cases. A failed assertion is reported and later independent cases can still run. The browser closes in @AfterSuite.

## Module sequence

| Steps | Area | Order |
|---|---|---|
| 1–4 | Start | Login → Home → Health → Revenue |
| 5–16 | People | Riders → Drivers → Driver Applications |
| 17–26 | Operations | Coupons → Notifications → Support → Live & SOS |
| 27–35 | Quick Ride | Overview → Unsatisfied Customers → Driver Broadcast → Ratings & Reviews → Revenue → All Rides |
| 36–45 | B2C ETS | Requests → Subscriptions → Plan trips → Trip history → Skipped rides → Location changes → Revenue |

## Checks in execution order

The path shows how to reach the module from Home. Filter tests verify the selected control. They do not validate every record or amount. The notification workflow leaves one canceled draft in history and sends nothing. Android and iOS scenarios are documented separately in README.md.

| Step | Test ID | Eclipse class | Module path | Action | Expected result |
|---:|---|---|---|---|---|
| 1 | TC_LOGIN_001_signIn | LoginTest | Home | Reload the signed-in dashboard | Vybe Cabs remains visible |
| 2 | TC_HOME_001 | HomeTest | Home | Open company health | Health opens |
| 3 | TC_HEALTH_001 | HealthTest | Home → Health | Select Last 7 days | Selection persists after loading |
| 4 | TC_REVENUE_001 | RevenueTest | Home → Revenue | Select Last 90 days | Selection persists after loading |
| 5 | TC_RIDERS_001 | RidersTest | Home → Riders | Select Name A to Z | Selection persists after loading |
| 6 | TC_RIDERS_002 | RidersTest | Home → Riders | Search for a missing record and clear the search | Empty state appears, then rows return after clearing |
| 7 | TC_RIDERS_003 | RidersTest | Home → Riders | Open the first record, verify its panel and close it | Detail panel opens and closes |
| 8 | TC_RIDERS_004 | RidersTest | Home → Riders | Advance one page and verify the original first row on return | Page changes and the original first row returns |
| 9 | TC_DRIVERS_001 | DriversTest | Home → Drivers | Select Verified | Selection persists after loading |
| 10 | TC_DRIVERS_002 | DriversTest | Home → Drivers | Search for a missing record and clear the search | Empty state appears, then rows return after clearing |
| 11 | TC_DRIVERS_003 | DriversTest | Home → Drivers | Preview driver registration and go back | Driver Applications opens |
| 12 | TC_DRIVERS_004 | DriversTest | Home → Drivers | Open application queue | Driver Applications opens |
| 13 | TC_DRIVERS_005 | DriversTest | Home → Drivers | Open the first record, verify its panel and close it | Detail panel opens and closes |
| 14 | TC_DRIVERS_006 | DriversTest | Home → Drivers | Advance one page and verify the original first row on return | Page changes and the original first row returns |
| 15 | TC_APPLICATIONS_001 | DriverApplicationsTest | Home → Driver Applications | Return to all drivers | Drivers opens |
| 16 | TC_APPLICATIONS_002 | DriverApplicationsTest | Home → Driver Applications | Inspect an application and return without a decision | Driver Applications opens |
| 17 | TC_COUPONS_001 | CouponsTest | Home → Coupons | Select Inactive | Selection persists after loading |
| 18 | TC_COUPONS_002 | CouponsTest | Home → Coupons | Search for a missing record and clear the search | Empty state appears, then rows return after clearing |
| 19 | TC_COUPONS_003 | CouponsTest | Home → Coupons | Discard and reopen coupon editor | The code field is empty on reopening |
| 20 | TC_NOTIFICATIONS_001 | NotificationsTest | Home → Notifications | Select Draft | Selection persists after loading |
| 21 | TC_NOTIFICATIONS_002 | NotificationsTest | Home → Notifications | Save a draft, cancel it and verify after reload | Draft becomes Canceled and stays canceled after reload with no delivery |
| 22 | TC_SUPPORT_001 | SupportTest | Home → Support | Select Resolved | Selection persists after loading |
| 23 | TC_SUPPORT_002 | SupportTest | Home → Support | Select Urgent | Selection persists after loading |
| 24 | TC_SUPPORT_003 | SupportTest | Home → Support | Open the first record, verify its panel and close it | Detail panel opens and closes |
| 25 | TC_SOS_001 | LiveSosTest | Home → Live & SOS | Select Resolved | Selection persists after loading |
| 26 | TC_SOS_002 | LiveSosTest | Home → Live & SOS | Select B2C commute | Selection persists after loading |
| 27 | TC_QUICK_001 | QuickRideOverviewTest | Home → Quick Ride → Overview | Select Last 7 days | Selection persists after loading |
| 28 | TC_UNSATISFIED_001 | UnsatisfiedCustomersTest | Home → Quick Ride → Unsatisfied Customers | Select No driver found | Selection persists after loading |
| 29 | TC_BROADCAST_001 | DriverBroadcastTest | Home → Quick Ride → Driver Broadcast | Select Driver accepted | Selection persists after loading |
| 30 | TC_RATINGS_001 | RatingsReviewsTest | Home → Quick Ride → Ratings & Reviews | Select Low (1 to 2 stars) | Selection persists after loading |
| 31 | TC_QUICK_REVENUE_001 | QuickRideRevenueTest | Home → Quick Ride → Revenue | Select Last 7 days | Selection persists after loading |
| 32 | TC_RIDES_001 | AllRidesTest | Home → Quick Ride → Rides | Select Cancelled | Selection persists after loading |
| 33 | TC_RIDES_002 | AllRidesTest | Home → Quick Ride → Rides | Select Cash | Selection persists after loading |
| 34 | TC_RIDES_003 | AllRidesTest | Home → Quick Ride → Rides | Return to Quick Ride overview | Quick Ride overview opens |
| 35 | TC_RIDES_004 | AllRidesTest | Home → Quick Ride → Rides | Open the first record, verify its panel and close it | Detail panel opens and closes |
| 36 | TC_REQUESTS_001 | EtsRequestsTest | Home → B2C ETS → ETS Requests | Open subscriptions | The destination heading appears |
| 37 | TC_SUBSCRIPTIONS_001 | SubscriptionsTest | Home → B2C ETS → Subscriptions | Select Shared | Selection persists after loading |
| 38 | TC_SUBSCRIPTIONS_002 | SubscriptionsTest | Home → B2C ETS → Subscriptions | Open pending requests | The destination heading appears |
| 39 | TC_SUBSCRIPTIONS_003 | SubscriptionsTest | Home → B2C ETS → Subscriptions | Open subscription details and return | Heading matches the selected rider, then Subscriptions returns |
| 40 | TC_PLAN_001 | PlanTripsTest | Home → B2C ETS → Plan trips | Select Home to office | Selection persists after loading |
| 41 | TC_PLAN_002 | PlanTripsTest | Home → B2C ETS → Plan trips | Advance one day and return | Date advances exactly one day and returns to its starting value |
| 42 | TC_HISTORY_001 | TripHistoryTest | Home → B2C ETS → Trip history | Select Premium | Selection persists after loading |
| 43 | TC_SKIPPED_001 | SkippedRidesTest | Home → B2C ETS → Skipped rides | Select Shared | Selection persists after loading |
| 44 | TC_LOCATION_001 | LocationChangesTest | Home → B2C ETS → Location changes | View approved and rejected requests | Approved and rejected section appears |
| 45 | TC_ETS_REVENUE_001 | EtsRevenueTest | Home → B2C ETS → Revenue | Select Premium | Selection persists after loading |

## Filter audit

Run FilterAuditTest in Eclipse with Run As → TestNG Test for a separate pass over the 22 module pages. It writes target/filter-audit.csv incrementally. Use FilterFollowupTest for the three status comparisons and FilterRecoveryTest for Active subscriptions and ride vehicle and payment rows. They write target/filter-followup.csv and target/filter-recovery.csv. The project launch includes these additional passes after step 45.

PASS records a visible row comparison or a no-match search. CONTROL_PASS only verifies selection. NO_DATA indicates missing comparison data. BLOCKED means loading or interaction prevented verification. PENDING marks untested dates. NONE marks a page without native dropdowns. FAIL, REVIEW and UNCONFIRMED need inspection. A green TestNG result alone cannot establish full filter coverage.

The Home paths in the table are navigation references. The browser stays in the current module when possible. The checks cover the web console and visible rows only.
DateFilterTest runs at priority 49 and writes target/date-filters.csv. EMPTY_RESULT means a populated table became empty for 1 January 2000. This does not establish inclusive boundary accuracy. The Plan trips check selects tomorrow in India Standard Time.
