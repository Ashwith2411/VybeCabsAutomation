# VybeCabsAutomation

## Test ID requirements

See the [developer checklist](Test-ID-checklist.html) or [CSV](Test-ID-checklist.csv). All explicit Selenium selectors use data-testid. All three portals use test IDs for login. Tests requiring new table, form and planning IDs may fail or skip until the frontend exposes them. Control inventories include only tagged elements. The browser audit for the checklist was separate from the automated test runs.

On a new checkout, copy login.properties.example to login.local.properties beside pom.xml. Enter the authorized test phones, OTP and HTTPS portal URLs. Use a trailing slash for B2C and omit it for B2B. Environment variables such as VYBE_B2BADMIN_PHONE and VYBE_OTP override the file. Use Java 17 or later, Maven and Chrome.

In Eclipse, refresh the project and open **src/test/java → com.vybecabs → AllApplications.java**. Choose **Run As → TestNG Test**. Maven users can run `mvn test -Dtest=AllApplications`. The launcher runs B2C Ops, B2B Ops, B2B Admin and then Company to trip sequentially. Each run has its own TestNG report in target/portals. No testng.xml is needed.

- [Automated cases](Test-cases.csv) includes 208 TestNG methods. Of these, 42 inventory visible controls. The other cases cover navigation, forms, filters, reports and workflows. Counts describe discovery, not live passes.
- [Manual cases](Manual-cases.csv) lists 116 checks including data changes, edge cases and device verification.
- [Company to trip](Workflow.md) describes how to enable the four cross-portal cases with approved test data. If missing, these tests skip and the launcher indicates incomplete coverage.
- Keep the project private. Keep login.local.properties and workflow.local.properties out of Git. B2C Ops includes a notification draft test. The optional workflow writes company, employee, request and trip records.

## Individual applications

Use one Eclipse project with one pom.xml. In Package Explorer, refresh the project with F5 and expand src/test/java > com.vybecabs using Hierarchical package presentation. Select a package and choose Run As > TestNG Test. For B2C Ops include subpackages. The Maven commands below select the entire folder from the project root.

| Application | Folder | Test methods | Command | Flow |
|---|---|---:|---|---|
| B2C Ops | b2cops | 77 | `mvn test "-Dtest=**/b2cops/**/*Test.java"` | [B2C Ops](Test-flow.md) |
| B2B Ops | b2bops | 68 | `mvn test "-Dtest=**/b2bops/**/*Test.java"` | [B2B Ops](B2B-Ops.md) |
| B2B Admin | b2badmin | 59 | `mvn test "-Dtest=**/b2badmin/**/*Test.java"` | [B2B Admin](B2B-Admin.md) |

The standard B2B module tests do not save records. Launch individual classes to isolate failures. The AllApplications launcher runs one portal at a time. A project-wide TestNG launch can initialize all suite logins together.

## B2C Ops

## Run in Eclipse

For an existing workspace, select the project and press F5. For a new workspace, use File > Import > Maven > Existing Maven Projects and choose the folder containing pom.xml. Use Java 17 or newer and Chrome.

- **All modules** — Right-click the project and choose Run As > Maven test. Alternatively, select src/test/java and choose Run As > TestNG Test with the TestNG plug-in.
- **One module** — Open src/test/java > com.vybecabs.b2cops.core > DriversTest.java, for example. Right-click the class and choose Run As > TestNG Test.
- **Command line** — Run `mvn test` for all classes, `mvn test -Dtest=RidersTest` for one class, or `mvn test -Dgroups=read` to exclude saved drafts. Add `-Dheadless=true` for background execution. Surefire writes results to target/surefire-reports. Eclipse TestNG writes to test-output.

## B2C Ops suite behavior

BrowserSession uses @BeforeSuite to open Chrome and sign in. @BeforeMethod checks the current session in place. Tests move directly between modules and stay on the page between cases. Startup retries only when the application fails to render. ModuleOrder applies the numbered TestNG priorities in both Eclipse and Maven. See Test-flow.md for the 45 workflow steps and filter checks. An expired session triggers login again. @AfterSuite closes the browser. Run serially because the suite shares one session. Maven discovers classes matching *Test.java through pom.xml.

Update login.local.properties when a portal address changes.

**Side effect** — TC_NOTIFICATIONS_002 saves a uniquely named SELENIUM_QA_ draft, verifies it, cancels it and checks the history after refresh. A canceled history entry remains. On interruption, check the reported draft title before canceling it manually. No delivery action is selected. Driver registration and coupon tests leave the editor without submitting. No test dispatches a vehicle or changes an existing account.

## Class index

| Package under com.vybecabs.b2cops | Classes |
|---|---|
| core | HomeTest, HealthTest, RevenueTest, RidersTest, DriversTest, DriverApplicationsTest, CouponsTest, NotificationsTest, SupportTest, LiveSosTest, LoginTest |
| quickride | QuickRideOverviewTest, UnsatisfiedCustomersTest, DriverBroadcastTest, RatingsReviewsTest, QuickRideRevenueTest, AllRidesTest |
| ets | EtsRequestsTest, SubscriptionsTest, PlanTripsTest, TripHistoryTest, SkippedRidesTest, LocationChangesTest, EtsRevenueTest |

## Automated cases

Each module checks its URL and visible heading. Filter tests verify the selected option after refresh becomes available. They do not reconcile every row against a database. Search cases require populated lists, paging cases require two pages, and detail cases require at least one matching record. Run the manual scenarios below for mobile synchronization and business outcomes.

| ID | Class | Action or result |
|---|---|---|
| TC_LOGIN_001_signIn | LoginTest | Reload the signed-in dashboard |
| TC_HOME_001 | HomeTest | Open company health |
| TC_HEALTH_001 | HealthTest | Select Last 7 days |
| TC_REVENUE_001 | RevenueTest | Select Last 90 days |
| TC_RIDERS_001 | RidersTest | Select Name A to Z |
| TC_RIDERS_002 | RidersTest | Search for a missing record and clear the search |
| TC_RIDERS_003 | RidersTest | Open the first record, verify its panel and close it |
| TC_RIDERS_004 | RidersTest | Advance one page and verify the original first row on return |
| TC_DRIVERS_001 | DriversTest | Select Verified |
| TC_DRIVERS_002 | DriversTest | Search for a missing record and clear the search |
| TC_DRIVERS_003 | DriversTest | Preview driver registration and go back |
| TC_DRIVERS_004 | DriversTest | Open application queue |
| TC_DRIVERS_005 | DriversTest | Open the first record, verify its panel and close it |
| TC_DRIVERS_006 | DriversTest | Advance one page and verify the original first row on return |
| TC_APPLICATIONS_001 | DriverApplicationsTest | Return to all drivers |
| TC_APPLICATIONS_002 | DriverApplicationsTest | Inspect an application and return without a decision |
| TC_COUPONS_001 | CouponsTest | Select Inactive |
| TC_COUPONS_002 | CouponsTest | Search for a missing record and clear the search |
| TC_COUPONS_003 | CouponsTest | Discard and reopen coupon editor |
| TC_NOTIFICATIONS_001 | NotificationsTest | Select Draft |
| TC_NOTIFICATIONS_002 | NotificationsTest | Save a draft, cancel it and verify after reload |
| TC_SUPPORT_001 | SupportTest | Select Resolved |
| TC_SUPPORT_002 | SupportTest | Select Urgent |
| TC_SUPPORT_003 | SupportTest | Open the first record, verify its panel and close it |
| TC_SOS_001 | LiveSosTest | Select Resolved |
| TC_SOS_002 | LiveSosTest | Select B2C commute |
| TC_QUICK_001 | QuickRideOverviewTest | Select Last 7 days |
| TC_UNSATISFIED_001 | UnsatisfiedCustomersTest | Select No driver found |
| TC_BROADCAST_001 | DriverBroadcastTest | Select Driver accepted |
| TC_RATINGS_001 | RatingsReviewsTest | Select Low (1 to 2 stars) |
| TC_QUICK_REVENUE_001 | QuickRideRevenueTest | Select Last 7 days |
| TC_RIDES_001 | AllRidesTest | Select Cancelled |
| TC_RIDES_002 | AllRidesTest | Select Cash |
| TC_RIDES_003 | AllRidesTest | Return to Quick Ride overview |
| TC_RIDES_004 | AllRidesTest | Open the first record, verify its panel and close it |
| TC_REQUESTS_001 | EtsRequestsTest | Open subscriptions |
| TC_SUBSCRIPTIONS_001 | SubscriptionsTest | Select Shared |
| TC_SUBSCRIPTIONS_002 | SubscriptionsTest | Open pending requests |
| TC_SUBSCRIPTIONS_003 | SubscriptionsTest | Open subscription details and return |
| TC_PLAN_001 | PlanTripsTest | Select Home to office |
| TC_PLAN_002 | PlanTripsTest | Advance one day and return |
| TC_HISTORY_001 | TripHistoryTest | Select Premium |
| TC_SKIPPED_001 | SkippedRidesTest | Select Shared |
| TC_LOCATION_001 | LocationChangesTest | View approved and rejected requests |
| TC_ETS_REVENUE_001 | EtsRevenueTest | Select Premium |

## Connected app acceptance tests — manual, pending devices

Use the same backend as the console and designated test-only accounts. Run each relevant scenario on Android and iOS. For paired rides, repeat with Android rider / Android driver, Android / iOS, iOS / Android and iOS / iOS. Record app versions, the run ID, masked record ID, IST timestamps, observed state on each device and the console, and pass, failure or blocked. Use an isolated test audience, sandbox payment provider and simulated emergency routing. If these are unavailable, mark the applicable test blocked. Never trigger real emergency dispatch or push to the live audience.

| ID | Preconditions and actions | Expected result |
|---|---|---|
| APP-01 | Sign in on each app with its assigned role. Relaunch, then sign out. | The correct account persists until sign-out. Protected screens require fresh sign-in afterward. |
| APP-02 | Register a test rider. Change their profile in the rider app. Search Riders by the known test identifier. | One matching record shows the updated name after refresh. Contact details remain masked by default. |
| APP-03 | Submit an incomplete driver application, then add the required sandbox documents and resubmit. | The incomplete form identifies missing fields. The complete submission appears once in Driver Applications. |
| APP-04 | Return one test document for correction. Replace it from the driver app. | The driver sees the correct reason and the revised submission returns to review with history intact. |
| APP-05 | Complete review of an eligible synthetic driver on the test backend. Toggle availability in the app. | The driver can go online. Drivers and Health reflect the same availability after refresh. |
| APP-06 | Create a Quick Ride with a test pickup and destination. Observe the matching driver and the broadcast lookup. | A single ride identifier links the request and broadcast, with matching vehicle type and fare quote. |
| APP-07 | Offer one ride to two test drivers and have both accept. | Only one assignment succeeds. The rider, both drivers and All Rides agree on the outcome. |
| APP-08 | Let one driver decline a request and the other time out. | Broadcast lookup distinguishes the responses. If no driver remains, the ride ends unassigned and appears under the relevant unsatisfied reason. |
| APP-09 | Have the assigned driver arrive, verify the trip start and complete a sandbox trip. | Each app advances in order. The web record shows the same pickup, completion time, driver and fare. |
| APP-10 | Cancel separate test rides before and after assignment as rider, then cancel another as driver. | All Rides shows the correct actor and reason. Both apps exit the active ride and show only applicable charges. |
| APP-11 | Disconnect the driver during an active trip. Reconnect and relaunch the rider app. | Status converges on the same trip. No second assignment or duplicate completion is created. |
| APP-12 | Pay a completed trip through the payment sandbox. Replay the success callback using the provider test console. | One receipt and one paid ride appear. The payment and revenue totals count it once. |
| APP-13 | Simulate a failed payment, retry and complete payment. Test a sandbox refund. | Failed and successful attempts stay distinct. The net amount reconciles across ride details, Quick Ride Revenue and Revenue. |
| APP-14 | Rate a completed trip from both apps. Include a two-star written review. | Ratings & Reviews shows the right author role and score. The low-rating and written-review filters include the record. |
| APP-15 | Create a test-only coupon restricted to the sandbox audience. Try fares below and at the minimum and a redemption beyond the limit. | The discount applies only to qualifying fares. Usage increments once per accepted use. Retire the test coupon afterward. |
| APP-16 | Try an expired or inactive test coupon in the rider app. | The rider sees an eligibility message and the original fare remains unchanged. |
| APP-17 | Save and cancel a notification draft. Check both apps in foreground and background. | History shows Canceled. Neither inbox receives the message. |
| APP-18 | In a test-only tenant, send a uniquely named notification to riders, then a different one to drivers. | Only the intended role receives each message. Check inbox, push permission behavior and history totals. |
| APP-19 | Schedule a test notification for an IST time, then cancel before delivery. | History reflects cancellation. Neither application receives it after the scheduled time. |
| APP-20 | Create a support ticket from each role linked to a test ride. Assign, reply and resolve in Support. | The author sees replies and final status. The other account cannot see the private conversation. History records each transition. |
| APP-21 | Simulate SOS for a test ride using isolated routing. Review and resolve the alert. | Live & SOS links the correct ride, role and timestamps. The resolved view contains one alert and the open queue clears. |
| APP-22 | Request Premium and Shared plans from separate test riders. Withdraw one and review the other. | The correct ETS Requests tabs show the two outcomes. The withdrawn request creates no active subscription. |
| APP-23 | Activate an approved test subscription using sandbox billing. | Plan, price, schedule and start date agree across the rider app, Subscriptions and ETS Revenue. |
| APP-24 | Plan a commute for subscribed riders. Assign an available test driver and check each app. | The correct riders see their pickup details and the driver sees one roster for that trip and direction. |
| APP-25 | Skip a future ride from the rider app before cutoff. Reopen Plan trips and Skipped rides. | The skip is recorded once. The active roster omits that rider on that date only. |
| APP-26 | Submit a location change for a future date. Test approval and rejection on separate requests. | Approved details apply on the chosen day. Rejected details leave the original route intact. Both outcomes appear in history. |
| APP-27 | Complete a test commute in the driver app. Open Trip history and search for its code. | Driver, rider count, direction and completion day match. The trip leaves the active queue. |
| APP-28 | Simulate renewal success and failure on distinct test subscriptions. | Subscription status and the rider billing view agree. Only successful payments increase ETS revenue. |
| APP-29 | Compare the same IST period in Health, Revenue, Quick Ride Revenue and ETS Revenue after a ride and subscription payment. | Matched records reconcile by payment date, including refunds. Check both sides of midnight IST. |
| APP-30 | Deny location or push permission on one test device and restore it later. | The app explains unavailable features, recovers after permission is restored and creates no duplicate booking or message. |




## Custom date ranges

The default range covers the last seven calendar days in India, including today. Both endpoints count. The tests use the portal’s displayed business dates. To choose dates, use **Run Configurations → TestNG → Arguments → VM arguments** in Eclipse. For example, enter the following on one line.

    -Ddate.from=2026-12-18 -Ddate.to=2026-12-24

Use the same date for both values to check one day. Use ISO dates (YYYY-MM-DD). Reversed ranges fail before the filter changes. To run from Maven, use the following command.

    mvn test "-Dtest=AllApplications" "-Ddate.from=2026-12-18" "-Ddate.to=2026-12-24"

For focused checks, run B2C DateFilterTest, the B2B module methods ending in _dates or the report card tests. The B2C filter audit also exercises Custom range. The date tests restore the original fields and reselect the prior preset when the app exposes it.

- **DATE PASS** means all inspected dates fell within the inclusive range. The console gives page and record counts and a breakdown by date. Days without records are omitted. This checks the dates returned by the portal. It does not establish that the backend returned every matching record.
- **DATE CONTROL_ONLY** means the fields were verified, but there were no identifiable dated records to validate. For summary screens this leaves aggregate totals unverified.
- **DATE NO_DATA** indicates an empty result message. No row dates were available.
- **DATE MISMATCH** identifies an unreadable or out-of-range value. Missing test IDs on visible table data are reported as failures.

The B2C detail file is target/date-filters.csv. All applications log date outcomes to the Eclipse console.