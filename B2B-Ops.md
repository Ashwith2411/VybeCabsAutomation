# B2B Ops | Selenium and TestNG

In VybeCabsAutomation, select com.vybecabs.b2bops and choose Run As > TestNG Test. Select an individual class to run one module.

The suite signs in once, checks authentication before each test and uses the sidebar to change pages. Run serially. The selected company is ashwith. No records are submitted or changed. A search without baseline table rows is skipped. Dropdown checks log which options had comparable rows. Date tests inspect the input types and initial range. Tab checks exercise controls without verifying report totals. See test-output for Eclipse runs or target/surefire-reports for Maven.

See [Test-cases.csv](Test-cases.csv) for the complete current sequence including validation, controls and pagination. The table below lists the original checks only.

| Original order | Class | Check |
|---|---|---|
| 1 | LoginTest | `authenticated()` |
| 2 | DashboardTest | `show("clients-client-card-button-l8")` |
| 3 | CompaniesTest | `show("clients-button-create-company")` |
| 4 | CompaniesTest | `options("clients-select-sort-companies","")` |
| 5 | CompaniesTest | `search("clients-input-search-companies")` |
| 6 | DriversTest | `show("drivers-button-add-driver")` |
| 7 | DriversTest | `options("drivers-select-sort-drivers","")` |
| 8 | DriversTest | `options("drivers-select-company","")` |
| 9 | DriversTest | `options("drivers-select-verification-state","VERIFICATION")` |
| 10 | DriversTest | `options("drivers-select-live-status","LIVE STATUS")` |
| 11 | DriversTest | `search("drivers-input-search-drivers")` |
| 12 | DriverApplicationsTest | `show("drivers-button-all-drivers")` |
| 13 | DriverApplicationsTest | `text("waiting for review")` |
| 14 | TripPlanningTest | `text("Ride requests")` |
| 15 | TripPlanningTest | `dates("requirements-requirements-list-input-plan-list-from","requirements-requirements-list-input-plan-list-to")` |
| 16 | TripPlanningTest | `options("requirements-requirements-list-select-plan-list-direction","DIRECTION")` |
| 17 | TripPlanningTest | `options("requirements-requirements-list-select-plan-list-sort","")` |
| 18 | TripPlanningTest | `search("requirements-requirements-list-input-search-by-name-or-employee-code")` |
| 19 | TripsTest | `dates("trips-input-l114","trips-input-l119")` |
| 20 | TripsTest | `options("trips-select-filter-by-status","STATUS")` |
| 21 | TripsTest | `options("trips-select-sort-trips","")` |
| 22 | TripsTest | `search("trips-input-search-trips-by-trip-code-vehicle-regist")` |
| 23 | LiveOperationsTest | `text("reporting GPS")` |
| 24 | EmployeesTest | `options("employees-select-sort-employees","")` |
| 25 | EmployeesTest | `search("employees-input-search-employees-by-name-code-phone-or-e")` |
| 26 | VehiclesTest | `options("vehicles-select-vehicle-type","TYPE")` |
| 27 | VehiclesTest | `search("vehicles-input-search-vehicles")` |
| 28 | ReportsTest | `text("Executive Dashboard")` |
| 29 | ReportsTest | `text("Daily Trip Summary")` |
| 30 | ReportsTest | `show("reports-report-card-button-open")` |
| 31 | SafetyTest | `dates("safety-input-l133","safety-input-l137")` |
| 32 | SafetyTest | `text("Coverage rating")` |
| 33 | SafetyTest | `click("safety-button-l167"); page.text("SOS")` |
| 34 | SafetyTest | `click("safety-button-l160"); page.text("Escort coverage")` |
| 35 | LogoutTest | `signOut()` |

