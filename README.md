# OrangeHRM PIM Automation Framework

Selenium WebDriver · Java · Maven · TestNG · Page Object Model

Automates **Login → PIM (Add Employee, Employee List, Reports, Configuration › Custom Fields) → Logout** on
https://opensource-demo.orangehrmlive.com/web/index.php/auth/login

## Contents

| Path | What it is |
|---|---|
| `docs/Automation_Test_Plan.md` | Scope, objectives, approach, execution strategy, risks |
| `docs/Test_Cases.md` / `Test_Cases.csv` | 48 automated + 3 manual cases (positive, negative, edge) |
| `docs/GIT_WORKFLOW.md` | Branching, commits, pull requests |
| `src/main/java/.../pages` | Page objects (all locators and UI actions) |
| `src/main/java/.../utils`, `config`, `driver`, `listeners` | Reusable components |
| `src/test/java/.../tests` | Test classes (scenarios + assertions only) |
| `src/test/resources/config.properties` | URL, credentials, browser, timeouts |
| `src/test/resources/suites/*.xml` | TestNG suites (full, smoke, negative) |

## Prerequisites

1. **JDK 11 or newer** (`java -version`), with **`JAVA_HOME`** pointing at the JDK folder
   (e.g. `C:\Program Files\Java\jdk-17`, not the `javapath` shim).
2. **Maven: nothing to install.** The project includes the Maven Wrapper (`mvnw` / `mvnw.cmd`), which downloads
   Maven 3.9.9 on first use. An installed Maven 3.8+ or IntelliJ's bundled Maven also works.
3. **Google Chrome** (latest). Selenium Manager downloads the matching driver automatically; no manual chromedriver needed.
4. Internet access to the demo site and Maven Central

Setting `JAVA_HOME` on Windows (PowerShell, current session):
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
```
To make it permanent: *System Properties → Environment Variables → New (user variable)* `JAVA_HOME`.

## Open in IntelliJ IDEA

1. **File → Open…** and choose the project folder (the one containing `pom.xml`).
2. When asked, **Trust Project**. IntelliJ imports the Maven project and downloads the dependencies (Selenium, TestNG, Extent Reports). If it does not, right-click `pom.xml` → **Maven → Reload project**.
3. Set **File → Project Structure → SDK** to JDK 11+.
4. Right-click a test class (e.g. `LoginTest`) or a suite file (`src/test/resources/suites/testng.xml`) → **Run**.

## Run from the command line

Use `./mvnw` (macOS/Linux/Git Bash) or `.\mvnw.cmd` (Windows PowerShell/cmd) in place of `mvn` if Maven
is not installed. The examples below use `mvn`.

```bash
# Full regression (default suite: testng.xml)
mvn clean test

# Smoke suite only
mvn clean test -Dsuite=testng-smoke.xml

# Negative + boundary scenarios
mvn clean test -Dsuite=testng-negative.xml

# Headless Chrome / other browser
mvn clean test -Dheadless=true
mvn clean test -Dbrowser=firefox

# One class or one method
mvn clean test -Dtest=LoginTest                 # -Dtest takes precedence over the suite file
mvn clean test -Dtest=LoginTest#validLoginOpensDashboard
```

Any key in `config.properties` can be overridden with `-Dkey=value`
(`-Dbase.url=...`, `-Dapp.username=...`, `-Dapp.password=...`, `-Dexplicit.wait.seconds=30`).

## Reports

After a run:

- **Extent HTML report:** `target/extent-report/ExtentReport.html` (groups, steps, embedded failure screenshots)
- **Failure screenshots:** `target/screenshots/`
- **TestNG / Surefire reports:** `target/surefire-reports/`

## Test groups

`smoke` · `regression` · `negative` · `boundary` · `login` · `logout` · `pim` · `add-employee` · `employee-list` · `reports` · `custom-fields`

## How the framework works (30-second tour)

```
Test (LoginTest)  ──calls──▶  Page object (LoginPage)  ──uses──▶  BasePage helpers (click, type, waits)
        │                              │
   assertions only            locators + actions only
```

- `BaseTest` opens a fresh browser per test, provides `loginAsAdmin()` and **cleanup registration**: data created by a test is deleted afterwards, even on failure.
- `BasePage` offers `click`, `type`, `selectOption`, `inputByLabel`, toast and validation-message readers; every wait is explicit (`WaitUtils`).
- Page methods return the next page object, so tests read like user steps:

```java
PersonalDetailsPage details = loginAsAdmin()
        .openPim()
        .openAddEmployee()
        .enterName(first, "", last)
        .saveExpectingSuccess();
Assert.assertEquals(details.getEmployeeName(), first + " " + last);
```

### Adding a new test
1. If a new screen is involved, create a page class extending `BasePage` (or `PimBasePage`) with locators and actions.
2. Add a `@Test` in the matching test class, with `groups` and a `description` that starts with the test case id.
3. Register cleanup for any data you create (`registerCleanup(...)`).
4. Add the case to `docs/Test_Cases.md` / `.csv`.

## Important notes

- The demo site is **shared**; data resets periodically and the site can be slow. Re-run a failing test before raising a defect.
- OrangeHRM allows at most **10 custom fields**. Tests delete the fields they create; if the demo has been filled by others, delete old fields manually first.
- Credentials in `config.properties` are the public demo credentials. For a real system pass them with `-Dapp.username` / `-Dapp.password` and never commit them.
- Locators are verified against the live demo (November 2026). The demo is upgraded from time to time; if a test fails with `NoSuchElement`/`Timeout`, inspect the element in Chrome DevTools and fix the locator in the matching page class only.
- **Label-based locators:** `inputByLabel("Employee Id")` finds the input inside the same `oxd-input-group` as the label. It matches the class token exactly, because `contains(@class,'oxd-input-group')` would also match the inner `oxd-input-group__label-wrapper` div.
- **Known app behaviour (TC_LOGOUT_04):** after logout, the browser Back button shows a cached copy of the dashboard until the page is reloaded; the session itself is closed. The test checks the session; the cached page is logged as a low-severity observation.

## Troubleshooting

| Symptom | Fix |
|---|---|
| `The JAVA_HOME environment variable is not defined correctly` | Set `JAVA_HOME` to the JDK folder (see Prerequisites) |
| `package org.openqa.selenium does not exist` in IntelliJ | Maven did not import: right-click `pom.xml` → Maven → Reload project |
| `SessionNotCreatedException` | Update Chrome, or run with `-Dbrowser=firefox` |
| Chrome opens then fails in CI/Linux | Use `-Dheadless=true` |
| `TimeoutException` on many tests | Demo site slow/down — check it in a browser; raise `-Dexplicit.wait.seconds=40` |
| Tests fail with "already exists" on custom fields | Remove leftover fields on Custom Fields page |

## Git

See `docs/GIT_WORKFLOW.md` for branch names, commit style and the pull-request checklist.
