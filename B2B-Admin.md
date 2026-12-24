# B2B Admin | Selenium and TestNG

In VybeCabsAutomation, select com.vybecabs.b2badmin and choose Run As > TestNG Test. Select an individual class to run one module.

The suite signs in once, checks authentication before each test and uses the sidebar to change pages. Run serially. The selected company is ashwith. No records are submitted or changed. A search without baseline table rows is skipped. Dropdown checks log which options had comparable rows. Date tests inspect the input types and initial range. Tab checks exercise controls without verifying report totals. See test-output for Eclipse runs or target/surefire-reports for Maven.

See [Test-cases.csv](Test-cases.csv) for the complete current sequence including validation, controls and pagination. The table below lists the original checks only.

| Original order | Class | Check |
|---|---|---|
| 1 | LoginTest | `authenticated()` |
| 2 | DashboardTest | `text("Employee transportation overview for ashwith.")` |
| 3 | DashboardTest | `tabs("dashboard-date-range-preset-","dashboard-date-range-preset-today")` |
| 4 | DashboardTest | `dates("report-from-input","report-to-input")` |
| 5 | EmployeesTest | `show("employees-add-button")` |
| 6 | EmployeesTest | `show("employees-upload-button")` |
| 7 | EmployeesTest | `options("employees-sort-select","")` |
| 8 | EmployeesTest | `search("employees-search-input")` |
| 9 | RideRequestsTest | `show("requests-add-toggle-button")` |
| 10 | RideRequestsTest | `show("requests-upload-excel-button")` |
| 11 | RideRequestsTest | `dates("requests-filter-from-input","requests-filter-to-input")` |
| 12 | RideRequestsTest | `search("requests-filter-search-input")` |
| 13 | RideRequestsTest | `tabs("requests-status-chip-","")` |
| 14 | TripsTest | `options("trips-status-select","STATUS")` |
| 15 | TripsTest | `dates("trips-from-input","trips-to-input")` |
| 16 | TripsTest | `search("trips-search-input")` |
| 17 | LiveTrackingTest | `show("live-map-fit-all-button")` |
| 18 | LiveTrackingTest | `tabs("live-filter-chip-","live-filter-chip-all")` |
| 19 | LiveTrackingTest | `click("live-tab-alerts"); page.show("live-tab-trips")` |
| 20 | LiveTrackingTest | `click("live-tab-trips"); page.show("live-trip-search-input")` |
| 21 | DriversTest | `options("fleet-sort-select","")` |
| 22 | DriversTest | `options("fleet-verification-select","VERIFICATION")` |
| 23 | DriversTest | `search("fleet-search-input")` |
| 24 | SafetyTest | `dates("safety-from-input","safety-to-input")` |
| 25 | SafetyTest | `show("safety-run-button")` |
| 26 | ReportsTest | `show("report-card-view-01")` |
| 27 | ReportsTest | `tabs("reports-tab-","reports-tab-all")` |
| 28 | ReportsTest | `show("report-card-view-02")` |
| 29 | LogoutTest | `signOut()` |

