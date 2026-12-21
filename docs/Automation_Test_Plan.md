# Automation Test Plan — OrangeHRM Demo (Login > PIM > Logout)

| |                                                                      |
|---|----------------------------------------------------------------------|
| **Application under test** | https://opensource-demo.orangehrmlive.com/web/index.php/auth/login   |
| **Document owner** | subhashini Lakshani                                                  |
| **Version** | 1.0                                                                  |
| **Date** | 6 November 2026                                                      |
| **Related documents** | `Test_Cases.md` / `Test_Cases.csv`, `../README.md` |

## 1. Purpose and objectives

This plan supports the QA Automation Learning & Practical Implementation initiative. The objectives are to:

1. Build a **maintainable, reusable** automation framework (Selenium WebDriver, Java, Maven, TestNG, IntelliJ IDEA) that other QAs can copy as a starting point for real projects.
2. Automate the high-value, repeatable checks for the agreed scope so they can run after every change in minutes instead of hours.
3. Practise industry standards: Page Object Model, explicit waits, independent tests, test-data hygiene, reporting, Git workflow and CI.

**Success measures:** all in-scope smoke tests pass on a clean run; regression suite is stable (no flaky failures across 3 consecutive runs); any QA can clone, build and run the suite from the README in under 15 minutes.

## 2. Scope

### 2.1 In scope (flow: Login > PIM > Logout)

| Area | Functions covered |
|---|---|
| Login | Valid login, invalid credentials, empty fields, masked password, forgot-password link, injection-style input |
| PIM > Add Employee | Mandatory fields, optional names, login details, required-field validation, duplicate Employee Id, field-length boundaries, password / username rules |
| PIM > Employee List | Page load, search by Id and by Name, no-result search, reset, delete |
| PIM > Reports | Page load, search, create / delete custom report, required and duplicate-name validation |
| PIM > Configuration > Custom Fields | Page load, add Text and Drop Down fields, delete, cancel, required-field, duplicate-name validation |
| Logout | Logout from dashboard and from PIM, session invalidation, Back button, direct URL access |

### 2.2 Out of scope
- Other modules (Admin, Leave, Time, Recruitment, etc.) and other PIM tabs (Optional Fields, Data Import, Reporting Methods...).
- Performance, load, security penetration and accessibility testing.
- Profile photo upload, file attachments, data import (low ROI for UI automation — tracked as manual cases).
- Mobile and responsive layouts; cross-browser matrix beyond Chrome (Firefox/Edge are supported by configuration but not part of the baseline).

## 3. Test approach

### 3.1 What gets automated and why
Selected by **business risk × repeatability × stability**. Smoke and core CRUD paths are automated first; negative and boundary checks follow because they are cheap once the page objects exist. Highly visual or one-off checks stay manual.

### 3.2 Test design techniques
Equivalence partitioning (valid / invalid inputs), boundary-value analysis (name 30 vs 31 chars, Employee Id 10 vs 11, password < 7, username < 5), error guessing (injection string, Back button after logout), and state-based checks (session before / after logout).

### 3.3 Framework architecture

```
src/main/java/.../automation
  config/     ConfigReader          settings from config.properties, overridable with -D
  driver/     DriverFactory         ThreadLocal WebDriver (Chrome / Firefox / Edge, headless option)
  pages/      BasePage + page objects (Login, Dashboard, PIM pages)   <- Page Object Model
  utils/      WaitUtils, DataGenerator, ScreenshotUtils, AssertUtils
  listeners/  TestListener, ExtentManager   HTML report + failure screenshots
src/test/java/.../tests   BaseTest + test classes (no locators here)
src/test/resources        config.properties, suites/*.xml
```

Design rules:
- **Page Object Model:** locators and UI actions live only in page classes; tests contain scenario steps and assertions only.
- **Waits:** explicit waits only (`WebDriverWait`), no `Thread.sleep`, no implicit wait. A shared helper waits for OrangeHRM's loading overlay.
- **Locators:** prefer stable attributes (`name`, label-based XPath helpers) over positional XPath or generated CSS classes.
- **Independent tests:** each test starts a fresh browser, creates the data it needs with unique values and removes it afterwards (registered cleanup runs even when the test fails).
- **Configuration over code:** URL, credentials, browser, headless mode and timeouts are configurable without editing code.
- **Fluent page methods** return the next page object, so tests read like user steps.

### 3.4 Test data strategy
All names, Employee Ids, usernames and report/field names are generated per run (`DataGenerator`). The demo site is **shared and reset periodically**, so tests never depend on pre-existing records, except read-only checks that use whatever the site already lists (e.g. first report in the list).

### 3.5 Assertions and reporting
TestNG assertions with meaningful messages. Each run produces an **Extent HTML report** (`target/extent-report/ExtentReport.html`) with groups, steps, and a screenshot embedded for every failure, plus the TestNG/Surefire reports in `target/surefire-reports`.

## 4. Execution strategy

| Suite file | Content | When |
|---|---|---|
| `testng-smoke.xml` | tests in group `smoke` (one per module) | before each commit / on every pull request |
| `testng.xml` | full regression for all modules | nightly or before release |
| `testng-negative.xml` | groups `negative` and `boundary` | targeted validation runs |

- Tests are tagged with groups: `smoke`, `regression`, `negative`, `boundary`, plus module groups (`login`, `logout`, `pim`, `add-employee`, `employee-list`, `reports`, `custom-fields`).
- Execution is **sequential by default** because the demo site is shared; the framework is thread-safe if parallel runs are needed later.
- CI: GitHub Actions workflow runs the smoke suite headless on every pull request and uploads the report as an artifact.

## 5. Test environment

| Item | Value |
|---|---|
| Application | OrangeHRM public demo (shared, data reset regularly) |
| Credentials | Admin / admin123 (public demo values, kept in `config.properties`) |
| Browser | Google Chrome (latest stable); Firefox / Edge optional |
| Runtime | JDK 11+ (source level 11; compile-checked on JDK 21), Maven 3.8+, IntelliJ IDEA |
| Network | Internet access to the demo site and Maven Central |

## 6. Entry and exit criteria

**Entry:** demo site reachable; framework builds (`mvn test-compile`); credentials valid.
**Exit:** all smoke tests pass; regression pass rate ≥ 95 % with every failure triaged (product defect / test defect / environment); report and screenshots archived.

## 7. Risks and mitigations

| Risk | Mitigation |
|---|---|
| Shared demo site: other users change or reset data, site may be slow or down | Unique generated data; no dependency on seeded records; generous but bounded explicit waits; re-run before raising defects |
| UI locators change between OrangeHRM releases | All locators sit in page classes — one place to fix; label-based helpers reduce breakage |
| Demo limits (max 10 custom fields) | Each test deletes what it creates; README explains manual cleanup |
| Async UI (loader overlays, autocomplete) causes flaky clicks | `WaitUtils` loader wait, click retry on stale / intercepted elements, wait for Employee Id prefill |
| Validation message wording differs by version | Assertions on stable fragments (e.g. "already exists", "at least 7") |

## 8. Deliverables

1. This test plan.
2. Test case design — `Test_Cases.md` and `Test_Cases.csv` (48 automated + 3 manual/future cases; positive, negative, edge).
3. Automation framework and tests (this repository).
4. Documentation — `README.md` (setup and execution).
5. Execution reports (allure).

## 9. Schedule

| Milestone | Target |
|---|---|
| Test plan and test cases reviewed | Week 1 |
| Framework skeleton + Login / Logout automated | Week 1–2 |
| PIM Add Employee, Employee List automated | Week 2–3 |
| PIM Reports, Custom Fields automated; CI added | Week 3–4 |
| Coursera specialization completed | **4 December 2026** |


## 10. Maintenance and next steps
- Add a retry-on-failure analyzer only if genuine environment flakiness is observed (avoid hiding real defects).
- Introduce data-driven tests (CSV/Excel/JSON) when the number of input combinations grows.
- Extend to other OrangeHRM modules using the same page-object structure.
- Run on Firefox/Edge and in Selenium Grid / cloud when the team needs a browser matrix.
