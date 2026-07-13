# OrangeHRM Enterprise Automation Framework

An enterprise-grade UI + API + Database test automation framework for the
[OrangeHRM](https://www.orangehrm.com/) demo application, built with Java 21,
Selenium 4, Cucumber BDD, TestNG, REST Assured, and JDBC — designed to be both
production-usable and interview-defensible (every architectural decision below
has a stated reason, not just a "because that's the pattern").

This project is being built **in phases**. Each phase adds one coherent layer
of the framework and is fully explained before the next phase starts.

## Progress

| Phase | Scope | Status |
|---|---|---|
| 1 | Architecture, folder structure, `pom.xml`, environment configuration | ✅ Done |
| 2 | DriverFactory, ThreadLocal WebDriver, BaseTest, BrowserFactory, ConfigReader | ✅ Done |
| 3 | Utilities, Wait strategies, Listeners, RetryAnalyzer, Reporting | ✅ Done |
| 4 | Page Objects and BasePage | ✅ Done (lean slice — Login/Dashboard/PIM; full breadth in Phase 7) |
| 5 | Cucumber framework and hooks | ✅ Done |
| 6 | TestNG integration (testng.xml, suites, 3-browser parallel) | ✅ Done |
| 7 | OrangeHRM automation scenarios (Login, Admin, PIM, Leave, ...) | ⬜ Next |
| 8 | Data-driven framework (Excel, CSV, JSON, DB) | ⬜ |
| 9 | REST Assured + JDBC integration | ⬜ |
| 10 | Parallel execution + Selenium Grid + Docker | ⬜ |
| 11 | Jenkins + GitHub Actions CI/CD | ⬜ |
| 12 | Optimization, refactoring, interview explanation | ⬜ |

---

## 1. Tech Stack

| Concern | Choice | Why |
|---|---|---|
| Language | Java 21 | LTS release; virtual threads/records/pattern matching available for future refactors |
| Browser automation | Selenium 4 | W3C WebDriver protocol, native Grid 4 relative-locators/DevTools support |
| Browser provisioning | WebDriverManager | Removes manual driver-binary management; resolves the right driver per browser/version automatically |
| Test runner | TestNG | Native parallel execution, data providers, flexible suite XML, retry analyzer hook |
| BDD | Cucumber | Business-readable specs (Gherkin) double as living documentation for non-technical stakeholders |
| Build | Maven | Dependency management + multi-environment profiles + standard CI plugin ecosystem |
| Logging | Log4j2 | Async, config-driven (XML), industry standard over java.util.logging |
| Reporting | ExtentReports + Allure + custom HTML | Extent for a rich local report, Allure for trend/history in CI, custom report matching the org's established look |
| Data-driven | Apache POI, OpenCSV, Jackson | Excel/CSV/JSON test-data sources without hand-rolled parsers |
| API testing | REST Assured | Given/When/Then-style fluent API assertions, same mental model as Cucumber |
| DB validation | JDBC + MySQL | Cross-check UI/API state directly against persisted data |
| CI/CD | Jenkins, GitHub Actions | Two pipelines shown deliberately — most enterprises run one on-prem (Jenkins) and one cloud-native (GitHub Actions) |
| Containerization | Docker + Selenium Grid | Reproducible, disposable browser nodes; no "works on my machine" |
| Code quality | Checkstyle, SpotBugs, JaCoCo | Style enforcement, static bug detection, coverage visibility — all runnable via `mvn verify` |

## 2. Design Patterns Used (and why)

- **Singleton** — `ConfigManager`, `ExtentManager`, `DBConnectionManager`. Each represents
  a resource that must have exactly one coordinating instance per JVM (or per
  thread, see below) to avoid duplicate file reads, duplicate report roots, or
  connection leaks.
- **Factory** — `BrowserFactory` (Phase 2) decides *which* `WebDriver` implementation to
  construct from a `Browser` enum, so callers never write `new ChromeDriver()` directly.
- **Strategy** — one browser-options-builder class per browser behind a common
  interface, so adding Safari later means adding a class, not editing an `if/else` chain.
- **Builder** — `EmployeeBuilder`, `UserBuilder`, REST Assured `RequestSpecBuilder` wrapper
  (Phase 8/9) — fluent, optional-field-friendly object construction instead of
  telescoping constructors.
- **Page Object Model** — one class per screen, exposing business-flow methods; isolates
  every locator so a UI change touches one file, not every test that uses that screen.
- **Dependency Injection** — Cucumber's PicoContainer (`cucumber-picocontainer`) injects a
  shared `WebDriver`/page-object graph into step-definition classes across files, instead
  of static/global state.
- **Fluent Interface** — Page objects return `this` (or the next page) from action methods
  so step definitions/tests read as a chained sentence:
  `loginPage.enterUsername(u).enterPassword(p).clickLogin();`

## 3. Why This Folder Structure

```
src/main/java/com/orangehrm/automation/
├── base/            Framework-agnostic setup/teardown logic shared by TestNG & Cucumber
├── pages/            One class per OrangeHRM screen — workflow methods, no shared UI bits
├── pageobjects/       Reusable UI *components* (nav bar, side menu, data grid) composed by pages
├── driver/            ThreadLocal<WebDriver> holder — "get/set/remove the current driver"
├── driverfactory/     Factory + Strategy — "how to build a Chrome/Firefox/Edge driver"
├── factory/           Non-driver object factories (Extent instance, Cucumber DI glue)
├── utilities/         Selenium interaction helpers (JS, dropdown, alert, frames, scroll...)
├── constants/         Centralized paths/timeouts/module names — no magic values elsewhere
├── configuration/     ConfigManager — environment-aware property loading
├── listeners/         TestNG ITestListener / ISuiteListener / IExecutionListener
├── reports/           ExtentManager, Allure helpers, custom HTML report builder
├── database/          JDBC connection + query execution for DB validation
├── api/               REST Assured request specs + API client classes
├── models/            Jackson POJOs shared by API/Excel/CSV/JSON layers
├── builders/          Builder-pattern object construction
├── enums/             Browser, Environment, UserRole, LeaveStatus, ...
├── exceptions/        Custom unchecked exceptions with actionable context
├── helper/            Non-Selenium data/IO helpers (random data, Excel/JSON/CSV wrappers)
├── logger/            Thin static Log4j2 wrapper
├── customwait/        FluentWait-based custom wait strategies beyond plain explicit waits
├── retry/             IRetryAnalyzer + IAnnotationTransformer for automatic test retry
└── screenshots/        Screenshot storage/naming/retention policy (capture logic lives in utilities)

src/test/java/com/orangehrm/automation/
├── testrunners/       @CucumberOptions runner classes (per suite: smoke/regression/module)
├── stepdefinitions/    Gherkin-to-Java bindings — call pages only, no locators
├── hooks/              @Before/@After/@BeforeStep/@AfterStep, delegating to base.BaseTest
└── tests/              Plain @Test classes for non-BDD scenarios (pure API/DB/data-driven)

src/test/resources/
├── features/           .gherkin feature files, grouped by module (login/admin/pim/leave)
├── testdata/            Misc test-data files not tied to one format
├── config/              config.properties + config-<env>.properties
├── json/                JSON-driven test data
├── properties/          Non-environment properties (e.g. endpoints.properties)
├── excel/                Excel-driven test data (.xlsx)
└── csv/                  CSV-driven test data
```

Two pairs of packages look redundant at a glance but are deliberately split by
responsibility, which is worth being able to explain in an interview:

- **`pages` vs `pageobjects`** — a *page* models one URL/screen and its business workflow
  (`LoginPage.loginAs(user)`); a *page object* (component) models a reusable UI widget that
  appears on many screens (the side menu, the generic data grid). Composition, not
  inheritance: pages hold a reference to the components they use.
- **`driver` vs `driverfactory`** — `driver` only knows how to *store/retrieve* the current
  thread's `WebDriver` (the ThreadLocal contract); `driverfactory` only knows how to
  *construct* one for a given browser. Neither class needs to know about the other's
  concern, which is what makes both independently unit-testable.
- **`utilities` vs `customwait` vs `screenshots`** — `utilities` covers everyday Selenium
  interaction helpers; `customwait` isolates wait *strategy* (FluentWait polling/ignored
  exceptions) since it's reused by listeners and utilities alike; `screenshots` owns file
  naming/storage policy, separate from the raw `getScreenshotAs()` capture call in
  `utilities`, so storage strategy (local disk today, S3 tomorrow) can change without
  touching capture code.

## 4. Environment Configuration (DEV / QA / UAT / PROD)

Configuration is layered, highest precedence last:

1. `config.properties` — defaults shared by every environment (timeouts, retry count, thread count).
2. `config-<env>.properties` — environment-specific overrides (`app.url`, DB credentials, admin creds).
3. `-D` system properties passed on the Maven command line — always win, for one-off overrides in CI.

The active environment is selected via a Maven profile, which just sets the `env`
property that Surefire forwards as a system property:

```bash
mvn clean test -Pdev                       # default profile if none specified
mvn clean test -Pqa   -Dbrowser=firefox
mvn clean test -Puat  -Dheadless=true
mvn clean test -Pprod -Dsuite=smoke.xml
```

`ConfigManager` (built in Phase 2) is the only class permitted to read these
files directly — everything else calls `ConfigManager.getInstance().get("key")`.

## 5. Build Verification

At the end of Phase 1, the project should compile cleanly with no test code yet:

```bash
mvn -q clean compile
```

Static analysis and coverage plugins (Checkstyle, SpotBugs, JaCoCo) are wired into
`mvn verify`, but are most meaningful once Phase 2+ adds real classes for them to analyze.

## 6. Driver Stack (Phase 2)

`BaseTest.initializeDriver()` resolves the browser from `ConfigManager`, builds a
`WebDriver` via `BrowserFactory` (Factory + Strategy over `ChromeDriverStrategy` /
`FirefoxDriverStrategy` / `EdgeDriverStrategy`), stores it in `DriverManager`
(`ThreadLocal<WebDriver>`), applies timeouts/window state, and navigates to
`app.url`. Verified end-to-end against the live OrangeHRM demo site with a
disposable smoke harness (Chrome, launched, title/URL asserted, driver quit) —
harness deleted once the stack was confirmed working, per Phase 2's scope.

```bash
mvn -q clean compile          # driver stack + config + exceptions
mvn -q clean test -Pqa -Dbrowser=firefox -Dheadless=true   # once Phase 6 test runners exist
```

## 7. Cross-Cutting Layer (Phase 3)

- **`logger.Log`** — static Log4j2 wrapper; resolves the real caller class via `StackWalker` so `Log.info(...)` call sites still log under their own class name.
- **`customwait`** — `FluentWaitFactory` (shared polling/ignored-exceptions config) + `CustomWait` (visible/clickable/text-present, plus `waitForAjaxComplete`, `waitForPageLoadComplete`, `waitForElementStable`).
- **`utilities`** — `ElementUtils` (the one wait-then-act entry point page objects use, with a JS-click fallback on `ElementClickInterceptedException`), `JavaScriptUtils`, `DropdownUtils`, `AlertUtils`, `FrameUtils`, `WindowUtils`, `ActionUtils`, `FileUploadUtils`, `ScreenshotUtils` (raw capture only).
- **`screenshots.ScreenshotManager`** — file naming/output directory/retention policy on top of `ScreenshotUtils`'s raw capture.
- **`retry`** — `RetryAnalyzer` (`IRetryAnalyzer`, re-runs up to `retry.count`) + `RetryAnnotationTransformer` (`IAnnotationTransformer`, attaches the analyzer to every `@Test` automatically — registered in `testng.xml` in Phase 6).
- **`reports`** — `ExtentManager` (Singleton `ExtentReports` + `ThreadLocal<ExtentTest>`, dark theme, flushed once per suite) and `AllureUtils` (screenshot/text attachment; `allure-testng`'s own listener captures pass/fail/steps automatically once wired in Phase 6).
- **`listeners`** — `TestListener` (`ITestListener`: logs + updates Extent per test, captures a failure screenshot into both Extent and Allure before teardown quits the driver), `SuiteListener` (`ISuiteListener`: environment banner on start, `ExtentManager.flush()` + `ScreenshotManager.cleanupOldScreenshots()` on finish), `ExecutionListener` (`IExecutionListener`: JVM-wide start/finish, reserved for future global setup).

Verified end-to-end with a disposable TestNG harness run programmatically (no `testng.xml` yet — that's Phase 6): a deliberately flaky test failed once and passed on `RetryAnalyzer`'s retry, a deliberately failing test produced a `FAIL`-logged Extent entry plus a saved `screenshots/*.png`, and `SuiteListener.onFinish` flushed a real `reports/extent/*.html` file. Harness deleted once confirmed working, per scope.

## 8. Cross-Browser BDD Layer (Phases 4–6)

A thin vertical slice — enough real page objects and scenarios to prove the whole
pipeline end-to-end — rather than every OrangeHRM module (that's Phase 7).

**Page objects (Phase 4):** `BasePage` (common `click`/`type`/`getText` delegation to
`ElementUtils`) + `LoginPage`, `DashboardPage`, `PimEmployeeListPage`. Every locator
was verified against the live DOM (not guessed) before being written — notably,
OrangeHRM renders every dropdown as a custom `div.oxd-select-text` widget, never a
native `<select>`, and its delete confirmation is a custom "Are you Sure?" modal,
not a native JS `confirm()`.

**Cucumber (Phase 5):** `hooks.Hooks` (`@Before`/`@After`, delegating to `BaseTest`
exactly like a TestNG `@BeforeMethod` would), two feature files
(`login.feature`, `pim_employee_list.feature`) covering login success/failure/logout
and PIM filter/delete-cancel, and `stepdefinitions.*` classes that call pages only.

**TestNG cross-browser parallel (Phase 6):** `testng.xml` declares three `<test>`
blocks (Chrome/Firefox/Edge) under `parallel="tests" thread-count="3"` — all three
browsers run concurrently in one `mvn test`, not sequentially. Each `<test>`'s
`browser` parameter reaches the driver via `configuration.BrowserContext`
(`ThreadLocal<String>`), set once per browser from
`testrunners.{Chrome,Firefox,Edge}Runner`'s `@BeforeClass`.

> **A real bug found and fixed while wiring this up:** the first version used
> `@Parameters("browser")` method-injection on each runner's `@BeforeClass` — under
> `parallel="tests"`, all three runners observably received the *first* `<test>`'s
> value regardless of their own (verified with a debug print before touching any
> logic). The fix reads the parameter directly off the injected `ITestContext`
> (`context.getCurrentXmlTest().getParameter("browser")`) instead of relying on
> `@Parameters` annotation resolution, which is unambiguous per `<test>`.
>
> Separately, Edge failed outright with `UnknownHostException: msedgedriver.azureedge.net`
> — WebDriverManager 5.9.2's Edge driver metadata still pointed at a retired Azure CDN
> mirror. Bumped to `webdrivermanager 6.3.4`, which resolves against the current
> `msedgedriver.microsoft.com` host.

**GRC-style HTML report:** `reports.GrcHtmlReportManager` ports the visual language of
the GRC Python project's `utilities/reporter.py` line-for-line — dark gradient header,
summary cards (Total/Passed/Failed/Pass%/Fail%), one row per test with a
click-to-expand colorized log panel, screenshot modal on failure — as plain
HTML/CSS/JS with zero external report library, same as the Python original. One
deliberate addition: a **Browser** column, since this suite runs the same scenario on
three browsers concurrently where the Python project only ran one. `logger.Log` grew
a `startCapture()`/`stopCapture()` per-thread buffer (not a custom Log4j2 appender/plugin)
so `TestListener` can hand each row exactly the log lines from that one test — the same
job Python's `Logger.start_test_capture()`/`stop_test_capture()` does. Retry-discarded
attempts (`RetryAnalyzer`) are intentionally excluded from this report — they're not a
meaningful outcome, just noise — so Total/Pass-rate always reflect real scenario results.

Verified with a full 3-browser parallel run against the live OrangeHRM demo site:
15 scenario executions (5 scenarios × 3 browsers), 0 failures, GRC-style report showing
15/15 passed (100%), written to `reports/orangehrm_<timestamp>.html`.

## 9. Running Tests

```bash
# Full cross-browser regression (Chrome + Firefox + Edge, in parallel)
mvn clean test

# One browser only (bypasses testng.xml — no parallelism, no retry/report listeners)
mvn test -Dtest=ChromeRunner
mvn test -Dtest=FirefoxRunner
mvn test -Dtest=EdgeRunner

# One scenario/tag, across whichever runner(s) you target
mvn test -Dtest=ChromeRunner -Dcucumber.filter.tags="@smoke"

# Different environment/browser default (still 3-browser parallel; only affects app.url/env)
mvn clean test -Pqa
```

Reports land in:
- `reports/orangehrm_<timestamp>.html` — the GRC-style report (open directly in a browser)
- `reports/extent/orangehrm-execution-report_<timestamp>.html` — ExtentReports
- `screenshots/*.png` — failure screenshots, referenced by both reports above

---
*Next: **Phase 7** — OrangeHRM automation scenarios (Admin, full PIM, Leave, ...).*
