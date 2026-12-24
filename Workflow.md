# Company → two employees → one trip

Run **com.vybecabs.AllApplications** as a TestNG test in Eclipse. The launcher opens each application in sequence. It starts the cross-portal scenario last with two new browser sessions. Each application signs in automatically. To run only the workflow, launch **com.vybecabs.workflow.CompanyToTripTest** or run `mvn test -Dtest=CompanyToTripTest`.

The CRM contacts and the employee pickup locations are separate from the test OTP. An employee's optional home address does not provide the mobile pickup point. Without the local file the four workflow tests are skipped. The manual and automated case lists are in Manual-cases.csv and Test-cases.csv.

## Using approved test data

Copy workflow.properties.example to workflow.local.properties beside pom.xml. Keep it private. Use the configured Admin account as managerial admin. Enter its approved email, a separate test operator, two employees with distinct names, codes, emails and mobiles, and an office location. Use 10-digit mobile numbers without +91. Use a new, unique company name starting with QA-. Each submitted record persists and a scheduled trip may be visible on connected mobile devices. Only use isolated test accounts and vehicles. No automatic deletion is performed.

1. **create** creates the company in B2B Ops using the default service settings, two 10 km slabs at ₹300 and ₹600 and ₹900 above the last slab. It then signs in to B2B Admin, checks the exact company and creates the two employees. The remaining steps are skipped. These prices are test inputs and must only be used for an isolated test company.
2. Set both employees' pickup points in the mobile app and make an approved driver and vehicle available to this company. Set date to an ISO date 1–6 days ahead in India and vehicle to the exact eligible registration. The vehicle must have at least two passenger seats.
3. **requests** resumes the same company, verifies both identities and pickup readiness, adds two 09:00 To office requests and assigns them together in Ops. The test checks for the same TRP code on both rows, then checks Scheduled status, the approved vehicle and both names in the Admin pickup list.
4. **assign** resumes after both requests already exist. It performs no company, employee or request creation. Use this if a driver was unavailable after adding requests.
5. **full** tries all stages in one pass. If the employees still need pickup points it stops at that prerequisite. Use requests after pickup setup. A new company also needs an eligible test vehicle before assignment.

If a save times out, check its exact company, employee code or trip before retrying. If one employee or one request was saved, reconcile that partial setup before resuming. A repeat run on an existing company must use a resume mode. Remove the local settings file from the project when no more writes are intended.

## Report interpretation

The launcher writes individual TestNG results to target/portals. A missing contact file or pending pickup point is a skip. A failure in one portal is recorded and the launcher continues to the next portal. Check child reports for skipped filters and no-data cases. A dry run verifies discovery only.

The target/controls TSV files are inventories of displayed controls in visited views. They include repeated instances and disabled states. They are overwritten per view. A listed control is not proof that an action was executed. Hidden, permission-specific and data-dependent views require matching records. No automated test here drives a native Android or iOS app.

