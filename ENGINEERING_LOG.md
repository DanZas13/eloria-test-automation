# Eloria Test Automation — Engineering Log

## Checkpoint 001 — 2026-12-14 (Pacific Time)

**Status:** Java/Maven/TestNG foundation verified; last run green. This file is a checkpoint prepared for placement in the project root, not evidence of a file already committed to the repository.

### Project and environment

- Project: `eloria-test-automation`, Windows, IntelliJ IDEA (Trial visible, exact IDE version not recorded).
- SDK: Eclipse Temurin Java 21 LTS (`temurin-21`, distribution selected 21.0.13.1).
- Maven execution through IntelliJ Maven tool window verified; exact Maven version and system CLI availability not verified.
- POM: `org.example:eloria-test-automation:1.0-SNAPSHOT`, Java source/target 21, UTF-8, default JAR packaging.
- TestNG `7.11.0` with `test` scope; Maven Surefire `3.5.4` explicitly configured.
- Maven Compiler Plugin `3.15.0` observed in IDE, not explicitly pinned.
- Codex via JetBrains Air, ACP Chat adapter v2.15.0 observed; ChatGPT authentication works. Medium reasoning effort observed.
- Git repository creation was not selected; Git/GitHub initialization has not been verified. Maven Wrapper reported absent.

### Current source baseline

`src/test/java/com/eloria/tests/EnvironmentSmokeTest.java`

```java
package com.eloria.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

public class EnvironmentSmokeTest {
    @Test
    public void verifyBasicCalculation() {
        Assert.assertEquals(2 + 2, 4);
    }
}
```

### Execution evidence

Executed via IntelliJ → Maven → Lifecycle → test (Maven `test` phase).

| Local time (PT) | Scenario | Tests / Failures / Errors / Skipped | Outcome |
|---|---|---|---|
| 21:07:34 | Empty project | No tests to run | BUILD SUCCESS |
| 21:24:42 | Assertion expected 4 | 1 / 0 / 0 / 0 | BUILD SUCCESS |
| 21:29:12 | Intentional incorrect expected 5 | 1 / 1 / 0 / 0 | BUILD FAILURE |
| 21:32:49 | Restored expected 4 | 1 / 0 / 0 / 0 | BUILD SUCCESS |

Intentional failure: `EnvironmentSmokeTest.verifyBasicCalculation:9 expected [5] but found [4]`.

Final Maven elapsed time: 4.779 s. The intentional failure was reverted. Standard Surefire output location: `target/surefire-reports` (contents not yet inspected).

### Decisions and working agreement

- Keep Java 21, Maven, TestNG. Selenium WebDriver is next for UI; REST Assured is planned later for APIs. POM (Page Object Model) will be introduced when useful. Do not confuse it with Maven's Project Object Model.
- Start with minimal working code; no speculative architecture or extra dependencies.
- Agent workflow: task → proposal → human review → approval → implementation → verification. Respect file scope and run permissions; show changes and explain them. A prompt is not an access control mechanism.
- Preserve the green baseline; verify actual number of executed tests, not just BUILD SUCCESS. No proprietary aviation data.

### Next proposed checkpoint (not implemented)

1. Place this log in the project root and establish a local Git baseline, subject to Denis's review; inspect Git state and ignore rules before committing generated or IDE-specific files.
2. Verify exact Maven/JDK execution environment as needed.
3. Choose a permitted public demo application and introduce a minimal Selenium UI smoke test after reviewing dependency versions. Keep existing TestNG test intact.

### Deferred / not implemented

Selenium, REST Assured, page objects, browser lifecycle management, test configuration/data, custom reporting/logging, GitHub remote, Maven Wrapper, CI/CD. Exact demo application is undecided. Full filesystem audit and cross-machine reproducibility not established.

## Checkpoint 002 — 2026-12-15 (Pacific Time)

**Status:** Git installed and verified. Local repository initialized
on `main`. Initial automation framework baseline committed.
Engineering log staged for addition.

### Git installation and environment

- Git for Windows installed and accessible from the command line.
- Verified version: `2.56.1.windows.2`.
- Executable: `C:\Program Files\Git\cmd\git.exe`.
- Local repository initialized in the project root.
- Current branch: `main`.
- No remote repositories configured.

### Version control and ignore rules

The existing `.gitignore` contains rules for:

- Maven-generated output (`target/`).
- IntelliJ IDEA project configuration and module files.
- Eclipse, NetBeans and VS Code configuration files.
- Kotlin metadata and generated build directories.
- macOS `.DS_Store` files.

The following rule explicitly excludes the entire local IntelliJ
IDEA configuration directory:

```gitignore
# Local IntelliJ IDEA settings
.idea/
```

Existing exceptions preserve the Maven Wrapper JAR and applicable
`target/` and `build/` directories inside source trees.

Verified that `.idea/` and `target/` are ignored and excluded
from the initial commit.

### Initial commit

| Property | Value |
|---|---|
| Commit | `04eddb6` |
| Branch | `main` |
| Date | 2026-12-15 07:07:31 PT |
| Message | `Initial automation framework setup` |
| Files changed | 3 |
| Insertions | 89 |

Committed files:

- `.gitignore`
- `pom.xml`
- `src/test/java/com/eloria/tests/EnvironmentSmokeTest.java`

This commit establishes the version-controlled Java 21, Maven
and TestNG foundation verified in Checkpoint 001.

### Repository status

This snapshot was taken using read-only Git commands before
Checkpoint 002 was appended to this journal.

```text
## main
A  ENGINEERING_LOG.md
!! .idea/
!! target/
```

- One commit exists on `main`.
- `ENGINEERING_LOG.md` is staged as a new file.
- The engineering log is not part of the initial commit.
- No unstaged changes or untracked files were observed.
- No remote repository is configured.

### Decisions and working agreement

- Maintain a local Git baseline before introducing Selenium.
- Keep generated build output and local IDE settings outside
  version control.
- Maintain the engineering log alongside the project source.
- Preserve previous checkpoints as historical records.
- Continue the established workflow:
  task → proposal → human review → approval →
  implementation → verification.
- Keep personal email addresses and credentials out of the log.

### Verification scope

Git installation, repository history, branch, committed files,
ignore rules and working tree status were inspected.

No builds or tests were executed during this inspection.
The last verified green test execution remains the result
recorded in Checkpoint 001.

### Next proposed checkpoint (not implemented)

1. Review and approve the engineering log update.
2. Commit the engineering log separately after approval.
3. Verify a clean working tree.
4. Continue preparation for the first Selenium UI smoke test,
   preserving the existing TestNG baseline.

### Deferred / not implemented

GitHub remote, Selenium WebDriver, REST Assured, page objects,
browser lifecycle management, test configuration/data, custom
reporting/logging, Maven Wrapper and CI/CD.

Exact Maven execution version and public demo application
remain to be verified or selected.

## Checkpoint 003 — 2026-12-15 (Pacific Time)

**Status:** Selenium WebDriver integrated. First browser smoke
test implemented and verified through successful execution,
intentional assertion failure and successful recovery. Both
smoke tests passing. Selenium integration committed. Working
tree clean at inspection time.

### Selenium WebDriver integration

Added Selenium Java to `pom.xml` with test scope.

| Component | Version / Configuration |
|---|---|
| Java | 21 LTS |
| TestNG | `7.11.0` |
| Maven Surefire Plugin | `3.5.4` |
| Selenium Java | `4.54.0` |
| Selenium dependency scope | `test` |
| Browser | Google Chrome |
| Execution mode | Visible, non-headless |
| Driver management | Selenium Manager |

Dependency added:

```xml
<dependency>
    <groupId>org.seleniumhq.selenium</groupId>
    <artifactId>selenium-java</artifactId>
    <version>4.54.0</version>
    <scope>test</scope>
</dependency>
```

Existing Java 21, TestNG and Maven Surefire configuration
preserved.

No additional driver management dependency, hardcoded driver
path or architectural components introduced.

### Regression verification after dependency integration

Denys manually executed the Maven test lifecycle after adding
Selenium and before introducing the browser smoke test.

| Tests run | Failures | Errors | Skipped | Outcome |
|---|---|---|---|---|
| 1 | 0 | 0 | 0 | BUILD SUCCESS |

The existing `EnvironmentSmokeTest` remained green after
Selenium dependency integration.

### First browser smoke test

Created:

`src/test/java/com/eloria/tests/BrowserSmokeTest.java`

- Package: `com.eloria.tests`
- Class: `BrowserSmokeTest`
- Test method: `verifyPageTitle()`
- Test framework: TestNG
- Browser automation: Selenium WebDriver

Official Selenium demonstration webpage:

https://www.selenium.dev/selenium/web/web-form.html

Expected page title: `Web form`

The test performs the following operations:

1. Initialize a visible Google Chrome browser session.
2. Navigate to the official Selenium Web form demonstration page.
3. Retrieve the page title using `driver.getTitle()`.
4. Verify the title using TestNG `Assert.assertEquals()`.
5. Terminate the browser session using `driver.quit()`.

The existing `EnvironmentSmokeTest` remains unchanged.

### Selenium Manager and driver management

Browser initialization:

```java
WebDriver driver = new ChromeDriver();
```

The implementation relies on Selenium's built-in Selenium Manager
for automatic ChromeDriver resolution when required.

Selenium Manager can detect the installed browser version,
resolve a compatible driver, download it when necessary and
reuse cached driver binaries.

No manually configured ChromeDriver executable path is required.

Default Selenium Manager cache location:

`~/.cache/selenium/`

Exact driver version, download activity and cache contents were
not independently inspected.

### Resource management and browser cleanup

The browser smoke test uses a `try-finally` structure.

```java
try {
    driver.get("https://www.selenium.dev/selenium/web/web-form.html");
    Assert.assertEquals(driver.getTitle(), "Web form");
} finally {
    driver.quit();
}
```

Once the WebDriver session has been successfully initialized,
the `finally` block ensures that browser cleanup is attempted
during normal completion and assertion failure.

`driver.quit()` terminates the WebDriver session and closes
its associated browser windows.

Denys visually confirmed that Chrome opened and closed
automatically during execution, including the intentional
assertion failure.

### Browser test execution evidence

All three executions below were performed manually by Denys.
Results were reported by Denys and were not independently
re-executed by the agent during journal preparation.

| Scenario | Tests / Failures / Errors / Skipped | Outcome | Total time |
|---|---|---|---|
| Initial successful execution | 2 / 0 / 0 / 0 | BUILD SUCCESS | 7.348 s |
| Intentional assertion failure | 2 / 1 / 0 / 0 | BUILD FAILURE | 3.328 s |
| Restored correct expected title | 2 / 0 / 0 / 0 | BUILD SUCCESS | 3.864 s |

#### Execution 1 — Initial successful execution

Expected title: `Web form`

Actual title: `Web form`

Both the environment smoke test and browser smoke test passed.

Chrome opened and closed automatically.

#### Execution 2 — Intentional assertion failure

The expected page title was intentionally changed to an
incorrect value.

```text
Expected: Eloria Airlines
Actual:   Web form
```

The browser smoke test failed as intended.

Maven reported BUILD FAILURE with one failed test and zero
errors. The browser closed automatically despite the assertion
failure.

This exercise demonstrated that:

- The browser test detects an incorrect expected result.
- TestNG records the assertion failure.
- Maven propagates the test failure to the build result.
- Browser cleanup executes during assertion failure.

#### Execution 3 — Successful recovery

The expected page title was restored to `Web form`.

```text
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 3.864 s
```

The green baseline was restored.

The correct expected title was subsequently confirmed through
read-only inspection of the committed source code.

### Observed non-blocking warnings

The following warnings were reported by Denys during execution.

#### SLF4J — No providers found

```text
SLF4J: No providers were found.
```

No SLF4J logging provider was available at runtime.

The warning did not prevent the smoke tests from executing
successfully.

Decision: Defer logging configuration until required.

#### Chrome DevTools Protocol version mismatch

- Chrome DevTools Protocol (CDP) version: 159.
- Closest version selected by Selenium: 158.

Selenium reported a CDP version mismatch and selected the
nearest supported version.

The warning did not prevent browser initialization, navigation,
page title verification or browser cleanup during the recorded
successful executions.

Decision: Monitor the warning. No dependency changes or
additional CDP configuration introduced at this stage.

Both warnings remain unresolved by design.

### Git checkpoint

Verified through read-only Git repository inspection.

| Property | Value |
|---|---|
| Commit | `4693e8b` |
| Branch | `main` |
| Date | 2026-12-15 10:56:06 PT |
| Message | `Add Selenium WebDriver and first browser smoke test` |
| Files changed | 2 |
| Insertions | 27 |
| Deletions | 0 |

Committed files:

- `pom.xml` — Selenium dependency added.
- `src/test/java/com/eloria/tests/BrowserSmokeTest.java` — new browser smoke test.

Previous commit `65adc27` contains the engineering log with
Checkpoints 001 and 002.

### Repository status

This snapshot was taken using read-only Git commands before
Checkpoint 003 was appended to the engineering log.

```text
## main
```

- Current HEAD: `4693e8b`.
- Working tree clean.
- No staged changes.
- No unstaged changes.
- No untracked files observed.

### Verification scope

Manually executed and observed by Denys:

- Regression test after Selenium dependency integration.
- Three browser test executions.
- Maven execution results and elapsed times.
- Intentional assertion failure and recovery.
- Visible Chrome startup and automatic shutdown.
- SLF4J and CDP warnings.

Independently verified by the agent through read-only inspection:

- Existing engineering checkpoints.
- Maven dependency and plugin configuration.
- Both smoke test source files.
- Restored expected page title.
- `try-finally` and `driver.quit()` implementation.
- Git commit history and commit contents.
- Current branch and clean working tree.

No builds or tests were executed by the agent during this
inspection.

### Engineering decisions

- Preserve the existing environment smoke test.
- Keep Selenium dependencies in test scope.
- Use Selenium Manager for driver management.
- Keep browser execution visible during initial development.
- Use explicit resource cleanup through `try-finally`.
- Verify both successful and intentionally failing scenarios.
- Restore and verify the green baseline before committing.
- Avoid unnecessary dependencies and premature abstractions.
- Defer non-blocking warning resolution.

### Current verified baseline

| Test class | Test method | Last reported result |
|---|---|---|
| `EnvironmentSmokeTest` | `verifyBasicCalculation()` | PASS |
| `BrowserSmokeTest` | `verifyPageTitle()` | PASS |

Last reported Maven execution:

```text
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 3.864 s
```

### Deferred / not implemented

Page Object Model, BaseTest, DriverFactory, shared browser
lifecycle management, explicit wait utilities, external test
configuration, logging provider configuration, CDP warning
resolution, custom reporting, REST Assured, Maven Wrapper,
GitHub remote and CI/CD.

Future framework components will be introduced incrementally
when justified by concrete testing requirements.

## Checkpoint 004 — 2026-12-15 (Pacific Time)

**Status:** First functional Selenium UI test implemented.
An intermittent element lookup failure was investigated and
addressed with a targeted explicit wait. Five consecutive
successful Maven executions reported by Denys. Changes committed.

### Manual exploration and test design

Denys inspected the official Selenium demonstration web form
using Chrome DevTools and examined the relevant HTML elements.

https://www.selenium.dev/selenium/web/web-form.html

| Element | Verified locator | Matches |
|---|---|---|
| Text input | `By.id("my-text-id")` | 1 |
| Submit button | `By.cssSelector("button[type='submit']")` | 1 |
| Confirmation message | `By.id("message")` | 1 |

Each selected locator matched exactly one element on its
respective page.

The CSS class selector `.form-control` matched nine elements
and was rejected for locating the individual text input.

Denys manually submitted the form using `Eloria Airlines`
and verified the expected confirmation message `Received!`.

### First functional UI test

Created:

`src/test/java/com/eloria/tests/WebFormTest.java`

- Package: `com.eloria.tests`
- Method: `verifySuccessfulFormSubmission()`
- Browser: visible Google Chrome
- Driver management: Selenium Manager
- Test data: `Eloria Airlines`
- Expected confirmation: `Received!`

The test uses separate `WebElement` variables and introduces:

| Method | Purpose |
|---|---|
| `findElement()` | Locate an element |
| `sendKeys()` | Enter text |
| `click()` | Submit the form |
| `getText()` | Retrieve visible confirmation text |

TestNG verification:

```java
Assert.assertEquals(actualMessage, "Received!");
```

Browser cleanup uses `try-finally` and `driver.quit()`.

Both existing smoke tests remain unchanged.

### Initial execution evidence

Denys manually executed the Maven test lifecycle twice
without changing the source code between executions.

| Run | Tests / Failures / Errors / Skipped | Outcome | Total time |
|---|---|---|---|
| 1 | 3 / 0 / 0 / 0 | BUILD SUCCESS | 5.842 s |
| 2 | 3 / 1 / 0 / 0 | BUILD FAILURE | 4.055 s |

The second execution exposed an intermittent failure and
demonstrated the importance of repeated test execution.

### Failure analysis

The original Surefire failure report was independently
inspected by the agent during investigation.

- Exception: `NoSuchElementException`
- Location: `WebFormTest.java:24` in the original implementation
- Failed locator: `By.id("message")`
- Implicit wait: 0
- Page load strategy: `normal`

The original implementation attempted to locate the
confirmation message immediately after `submitButton.click()`.

Selenium could not locate the element at lookup time.
The assertion was never reached.

A synchronization issue following form submission was the
leading hypothesis. The available evidence did not conclusively
establish the root cause.

### Synchronization improvement

Replaced the immediate confirmation element lookup with a
targeted explicit wait.

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
WebElement confirmationMessage = wait.until(
        ExpectedConditions.visibilityOfElementLocated(By.id("message")));
```

The wait allows up to ten seconds for the confirmation element
to become visible and returns the element as soon as the
condition succeeds.

All existing locators, test data, assertion and browser cleanup
were preserved.

No implicit waits, `Thread.sleep()`, automatic test retries,
additional dependencies or architectural components introduced.

### Post-fix verification

Denys reported five consecutive successful Maven test
executions following the explicit wait implementation.

| Metric | Result |
|---|---|
| Consecutive successful Maven runs | 5 |
| Tests per run | 3 |
| Successful individual test executions | 15 |
| Failures | 0 |
| Last Maven execution | BUILD SUCCESS |
| Last Maven total time | 3.455 s |

Individual timings for the first four post-fix executions
were not recorded in this checkpoint.

Improved reproducibility was observed. Five consecutive
successful runs provide encouraging evidence, although
absolute stability is not guaranteed.

### Remaining warning

The existing Chrome DevTools Protocol compatibility warning
remains present.

- Requested CDP version: 159.
- Closest supported version selected: 158.

The warning was independently confirmed in the latest
Surefire XML report and remained non-blocking during the
recorded successful execution.

Decision: Continue monitoring without changing dependencies.

### Git checkpoint

Verified through read-only Git repository inspection.

| Property | Value |
|---|---|
| Commit | `a108a3b` |
| Branch | `main` |
| Message | `Add functional web form test with explicit wait` |
| Files changed | 1 |
| Insertions | 38 |
| Deletions | 0 |

Committed file:

- `src/test/java/com/eloria/tests/WebFormTest.java`

Previous commit `89c8f82` documents Checkpoint 003.

### Repository status

Snapshot taken before Checkpoint 004 was appended.

```text
## main
```

- Current HEAD: `a108a3b`.
- Working tree clean.
- No staged, unstaged or untracked changes observed.

### Verification scope

Manually performed and reported by Denys:

- Chrome DevTools exploration and locator uniqueness checks.
- Manual form submission and confirmation message verification.
- Initial successful and failed Maven executions.
- Five consecutive successful post-fix Maven executions.
- Reported Maven total execution times.

Independently verified by the agent through read-only inspection:

- Original Surefire failure evidence during investigation.
- Current test implementation and explicit wait.
- Existing smoke tests and Maven configuration.
- Latest retained Surefire report containing three passing tests.
- CDP compatibility warning.
- Git commit, commit contents and clean working tree.

No builds or tests were executed by the agent during this
checkpoint preparation.

### Current verified baseline

| Test class | Test method | Last reported result |
|---|---|---|
| `EnvironmentSmokeTest` | `verifyBasicCalculation()` | PASS |
| `BrowserSmokeTest` | `verifyPageTitle()` | PASS |
| `WebFormTest` | `verifySuccessfulFormSubmission()` | PASS |

### Engineering lessons and decisions

- Inspect HTML and verify locator uniqueness before automation.
- Repeat successful tests to evaluate reproducibility.
- Investigate failures using execution reports and source code.
- Distinguish confirmed evidence from root-cause hypotheses.
- Apply explicit waits to specific observable conditions.
- Preserve assertions and avoid masking failures with retries.
- Introduce framework abstractions only when justified.

## Checkpoint 005 — 2026-12-15 (Pacific Time)

**Status:** First controlled architectural refactoring completed.
Browser lifecycle management centralized in BaseTest. Existing
test behavior preserved. Regression, controlled failure and
recovery verification completed. Changes committed.

### Refactoring objective and architecture

Duplicated browser initialization and cleanup were removed
from BrowserSmokeTest and WebFormTest.

Created:

`src/test/java/com/eloria/base/BaseTest.java`

The shared abstract base class introduces:

- A protected, non-static `WebDriver` field.
- Shared browser initialization and cleanup.
- Inheritance through `extends BaseTest`.
- Separation of browser lifecycle management from test logic.
- Application of the DRY (Don't Repeat Yourself) principle.

| Class | Responsibility |
|---|---|
| `BaseTest` | Shared browser lifecycle management |
| `BrowserSmokeTest` | Page title verification |
| `WebFormTest` | Functional form submission verification |
| `EnvironmentSmokeTest` | Independent Java and TestNG smoke test |

BrowserSmokeTest and WebFormTest extend BaseTest.
EnvironmentSmokeTest remains unchanged and independent.

### TestNG lifecycle management

`@BeforeMethod` — `setUp()`

- Initializes a new ChromeDriver instance before each browser
  test method.
- Preserves visible Chrome execution and Selenium Manager.
- Provides an independent browser session for each test method.

`@AfterMethod(alwaysRun = true)` — `tearDown()`

- Requests cleanup even after a test failure.
- Checks that the driver reference is non-null.
- Calls `driver.quit()` to terminate the browser session.
- Resets the driver reference to null after successful cleanup.

The current architecture supports sequential execution only.

### Behavior preservation

The refactoring preserved:

- All three existing test methods and assertions.
- The existing Selenium demonstration page URL used by both browser tests.
- All three manually verified form locators.
- Test data `Eloria Airlines`.
- Expected page title `Web form`.
- Expected confirmation message `Received!`.
- The 10-second explicit wait using
  `ExpectedConditions.visibilityOfElementLocated`.

No additional dependencies, static WebDriver, ThreadLocal,
DriverFactory, Page Objects, configuration management or
parallel execution introduced.

### Manual verification reported by Denys

Denys manually executed the Maven test lifecycle and visually
observed browser initialization and cleanup.

| Scenario | Tests executed | Failures | Outcome | Maven total time |
|---|---|---|---|---|
| Initial regression | 3 | 0 | BUILD SUCCESS | 7.411 s |
| Controlled assertion failure | 3 | 1 | BUILD FAILURE | 4.250 s |
| Latest successful recovery run | 3 | 0 | BUILD SUCCESS | 3.532 s |

#### Controlled assertion failure

The expected page title in BrowserSmokeTest was intentionally
changed to an incorrect value.

- Expected: `Eloria Airlines`
- Actual: `Web form`

The assertion failed as intended.

Denys visually confirmed that both browser windows closed
automatically despite the intentional failure.

The correct expected title `Web form` was subsequently restored.

#### Post-restoration reproducibility verification

Denys reported five consecutive successful Maven executions
after restoring the correct assertion.

| Metric | Result |
|---|---|
| Consecutive successful Maven runs | 5 |
| Tests per execution | 3 |
| Successful individual test executions | 15 |
| Failures | 0 |
| Latest Maven total time | 3.532 s |

Automatic opening and closing of both browser windows were
observed throughout the verification runs.

### Independently verified evidence

The agent inspected the retained Surefire and TestNG reports
using read-only operations.

Reports inspected:

- `target/surefire-reports/TestSuite.txt`
- `target/surefire-reports/TEST-TestSuite.xml`
- `target/surefire-reports/testng-results.xml`

Latest retained execution:

| Metric | Result |
|---|---|
| Tests run | 3 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Surefire suite duration | 2.396 s |

Inherited TestNG lifecycle execution was confirmed.

| Test class | setUp() | Test method | tearDown() |
|---|---|---|---|
| `EnvironmentSmokeTest` | N/A | PASS | N/A |
| `BrowserSmokeTest` | PASS | PASS | PASS |
| `WebFormTest` | PASS | PASS | PASS |

The Surefire suite duration and manually reported Maven total
time represent different execution scopes.

The final code review confirmed:

- Correct BaseTest inheritance and lifecycle annotations.
- Restoration of the original page title assertion.
- Preservation of locators, assertions, test data and explicit wait.
- Unchanged EnvironmentSmokeTest and Maven configuration.
- No unintended or unrelated source code changes.

The retained reports independently confirm the latest successful
execution. Earlier runs and visual browser observations were
reported by Denys.

### Known limitations and unresolved warnings

- Five consecutive successful executions provide regression
  confidence. Absolute stability is not guaranteed.
- Browser initialization and cleanup exception scenarios have
  not been independently tested.
- The existing SLF4J provider warning remains unresolved.
- The CDP 159/158 compatibility warning remains unresolved
  and was confirmed in the latest Surefire XML report.
- Parallel execution is unsupported by the current design.

No warning remediation was introduced during this refactoring.

### Git checkpoint

Verified through read-only Git repository inspection.

| Property | Value |
|---|---|
| Commit | `eb16b35` |
| Branch | `main` |
| Date | 2026-12-15 16:22:17 PT |
| Message | `Refactor browser lifecycle management into BaseTest` |
| Files changed | 3 |
| Insertions | 39 |
| Deletions | 30 |

Committed files:

- `src/test/java/com/eloria/base/BaseTest.java` — created.
- `src/test/java/com/eloria/tests/BrowserSmokeTest.java` — refactored.
- `src/test/java/com/eloria/tests/WebFormTest.java` — refactored.

Previous commit `ebb4843` documents Checkpoint 004.

### Repository status

Snapshot taken before Checkpoint 005 was appended.

- Current branch: `main`.
- Current HEAD: `eb16b35`.
- Working tree clean.
- No staged, unstaged or untracked changes observed.

No builds or tests were executed by the agent during this
checkpoint preparation.

### Engineering lessons and decisions

- Introduce abstractions in response to demonstrated duplication.
- Separate browser lifecycle management from test behavior.
- Use inheritance to share common TestNG lifecycle methods.
- Maintain independent browser sessions for test isolation.
- Verify cleanup during controlled assertion failures.
- Preserve existing behavior during structural refactoring.
- Review execution reports alongside manual observations.
- Continue incremental, evidence-based framework development.

## Checkpoint 006 — December 15–16, 2026 (Pacific Time)

**Status:** First Page Object Model refactoring completed.
Page interactions and synchronization encapsulated in dedicated
page objects. Existing test behavior preserved. Regression,
controlled failure and recovery verification completed.
Changes committed.

### Refactoring objective and architecture

Introduced the Page Object Model (POM) to separate webpage
implementation details from test scenarios and assertions.

Created:

- `src/test/java/com/eloria/pages/WebFormPage.java`
- `src/test/java/com/eloria/pages/ConfirmationPage.java`

Refactored:

- `src/test/java/com/eloria/tests/WebFormTest.java`

| Class | Responsibility |
|---|---|
| `BaseTest` | Browser initialization and cleanup |
| `WebFormPage` | Form navigation, locators and interactions |
| `ConfirmationPage` | Confirmation synchronization and text retrieval |
| `WebFormTest` | Test scenario, test data and assertions |

Both page objects receive the existing WebDriver through
constructor injection and store it in a private final field.

Browser lifecycle ownership remains with BaseTest.

### Page object implementation

#### WebFormPage

Encapsulates the demonstration page URL and form interactions.

https://www.selenium.dev/selenium/web/web-form.html

| Method | Responsibility |
|---|---|
| `open()` | Navigate to the demonstration form |
| `enterText(String text)` | Enter the supplied test data |
| `submit()` | Click Submit and return a ConfirmationPage |

The `submit()` method represents navigation between two
distinct webpages by returning a new ConfirmationPage
instance using the same WebDriver session.

#### ConfirmationPage

Encapsulates the confirmation message locator and the existing
explicit wait.

`getConfirmationMessage()` waits up to ten seconds for the
confirmation element to become visible and returns its visible
text using `getText()`.

The synchronization condition remains
`ExpectedConditions.visibilityOfElementLocated`.

### Behavior preservation

All previously verified locators were preserved.

| Element | Locator |
|---|---|
| Text input | `By.id("my-text-id")` |
| Submit button | `By.cssSelector("button[type='submit']")` |
| Confirmation message | `By.id("message")` |

The refactoring also preserved:

- Test method `verifySuccessfulFormSubmission()`.
- Test data `Eloria Airlines`.
- Expected confirmation message `Received!`.
- TestNG assertion `Assert.assertEquals(actualMessage, "Received!")`.
- The 10-second explicit wait introduced in Checkpoint 004.
- Independent browser sessions and the BaseTest lifecycle.
- Existing browser and environment smoke tests.

Test data and assertions remain inside WebFormTest.

No additional dependencies, BasePage, PageFactory, DriverFactory,
shared wait utilities or configuration management introduced.

### Manual verification

The following Maven executions and browser observations were
manually performed and reported during December 15, 2026.

| Scenario | Result | Maven total time |
|---|---|---|
| Initial regression | 3 passed, BUILD SUCCESS | 9.574 s |
| Controlled assertion failure | Expected failure, BUILD FAILURE | 5.096 s |
| Latest successful recovery run | 3 passed, BUILD SUCCESS | 3.660 s |

#### Controlled assertion failure

The expected confirmation message in WebFormTest was
intentionally changed to an incorrect value.

- Expected: `Eloria Airlines!`
- Actual: `Received!`

The assertion failed as intended.

Automatic browser initialization and cleanup were manually
observed, including during the intentional failure.

The correct expected confirmation message `Received!`
was subsequently restored.

#### Post-restoration reproducibility verification

Five consecutive successful Maven executions were reported
after restoring the correct assertion.

| Metric | Result |
|---|---|
| Consecutive successful Maven runs | 5 |
| Tests per execution | 3 |
| Successful individual test executions | 15 |
| Failures | 0 |
| Latest Maven total time | 3.660 s |

Individual timings for the preceding four successful recovery
runs were not recorded in this checkpoint.

### Independently verified evidence

The agent inspected the committed source code and retained
execution reports using read-only operations.

Reports inspected:

- `target/surefire-reports/TestSuite.txt`
- `target/surefire-reports/TEST-TestSuite.xml`
- `target/surefire-reports/testng-results.xml`

Latest retained reports dated December 15, 2026:

| Metric | Result |
|---|---|
| Tests run | 3 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Surefire suite duration | 2.486 s |

TestNG lifecycle verification:

| Test class | setUp() | Test method | tearDown() |
|---|---|---|---|
| `EnvironmentSmokeTest` | N/A | PASS | N/A |
| `BrowserSmokeTest` | PASS | PASS | PASS |
| `WebFormTest` | PASS | PASS | PASS |

The independently verified Surefire suite duration and manually
reported Maven total time represent different execution scopes.

The final source review confirmed:

- Correct page object boundaries and constructor injection.
- Preservation of locators, test data and synchronization.
- Restoration of the original confirmation assertion.
- Unchanged BaseTest and smoke tests.
- Unchanged Maven configuration.
- No unintended or unrelated modifications.

The retained reports confirm the latest successful execution.
Earlier executions, the controlled assertion failure and visual
browser observations were manually reported.

### Known limitations and unresolved warnings

- Five consecutive successful runs provide reproducibility
  evidence. Absolute stability is not guaranteed.
- The existing SLF4J provider warning remains unresolved.
- The CDP 159/158 compatibility warning remains unresolved
  and was confirmed in the latest retained Surefire XML report.
- Browser initialization and cleanup exception scenarios
  have not been independently tested.
- Parallel execution remains unsupported.
- The demonstration form displays a generic confirmation.
  The test does not verify server-side persistence or processing
  of the exact submitted value.
- The functional test depends on the availability of an
  external Selenium demonstration website.

No warning remediation was introduced during this refactoring.

### Git checkpoint

Verified through read-only Git repository inspection.

| Property | Value |
|---|---|
| Commit | `9fc2661` |
| Branch | `main` |
| Date | 2026-12-16 16:16:57 PT |
| Message | `Refactor WebFormTest using Page Object Model` |
| Files changed | 3 |
| Insertions | 61 |
| Deletions | 16 |

Committed files:

- `WebFormPage.java` — created.
- `ConfirmationPage.java` — created.
- `WebFormTest.java` — refactored.

Previous commit `4701ecd` documents Checkpoint 005.

### Repository status

Snapshot taken before Checkpoint 006 was appended.

- Current branch: `main`.
- Current HEAD: `9fc2661`.
- Working tree clean.
- No staged, unstaged or untracked changes observed.

No builds or tests were executed by the agent during this
checkpoint preparation.

### Engineering lessons and acquired skills

- Apply the Page Object Model to existing functional tests.
- Encapsulate locators using private final fields.
- Share WebDriver through constructor injection.
- Represent page transitions through method return types.
- Associate synchronization with the page owning the element.
- Keep test data and assertions within test classes.
- Separate browser lifecycle, page interactions and test intent.
- Preserve behavior during incremental refactoring.
- Validate structural changes through regression testing,
  controlled failures and repeated successful executions.
- Distinguish manual observations from independently
  inspected execution evidence.

## Checkpoint 007 — December 16, 2026 (Pacific Time)

**Status:** Functional coverage expanded through radio button
selection and mutual exclusivity verification. Existing Page
Object Model reused. Controlled failure and successful recovery
completed. Four tests passing. Changes committed.

### Manual exploration and test design

Manual exploration was performed using Chrome DevTools on
the official Selenium demonstration web form.

https://www.selenium.dev/selenium/web/web-form.html

| Element | Verified locator | Matches | Initial state |
|---|---|---|---|
| First radio button | `By.id("my-radio-1")` | 1 | Selected |
| Second radio button | `By.id("my-radio-2")` | 1 | Unselected |

Both radio buttons belong to the same HTML group through
the shared attribute `name="my-radio"`.

Manual interaction confirmed that selecting the second radio
button automatically deselects the first.

### HTML attributes and current selection state

The HTML `checked` attribute defines the default checked
state of a radio button.

The current selection state can change during user interaction
while the original HTML attribute remains unchanged.

Selenium's `isSelected()` method retrieves the current
selection state as a Boolean value.

This distinction is essential when verifying state transitions
after user interactions.

### Page Object Model reuse

Extended the existing WebFormPage with two private locators
and three public methods.

| Method | Responsibility |
|---|---|
| `isFirstRadioSelected()` | Retrieve the first radio button's current state |
| `isSecondRadioSelected()` | Retrieve the second radio button's current state |
| `selectSecondRadio()` | Click the second radio button |

Added `verifyRadioButtonSelection()` to WebFormTest.

The existing `verifySuccessfulFormSubmission()` method remains
unchanged.

The implementation reuses the existing BaseTest lifecycle
and WebFormPage without introducing additional dependencies,
waits, page objects or architectural abstractions.

### Boolean assertions and state transitions

Four TestNG assertions verify the initial states and the
resulting states after selecting the second radio button.

| Radio button | Initial state | After selecting second |
|---|---|---|
| First | Selected | Deselected |
| Second | Unselected | Selected |

The test uses:

- `Assert.assertTrue()` for expected selected states.
- `Assert.assertFalse()` for expected unselected states.
- Descriptive failure messages identifying the affected
  control and expected state.

The final assertion verifies mutual exclusivity by checking
that the first radio button becomes deselected.

### Manual execution evidence

The following Maven results and browser observations were
manually reported.

| Scenario | Result | Maven total time |
|---|---|---|
| Initial regression | 4 passed, BUILD SUCCESS | 15.678 s |
| Controlled assertion failure | Expected failure, BUILD FAILURE | 6.949 s |
| Latest successful recovery run | 4 passed, BUILD SUCCESS | 4.521 s |

#### Controlled assertion failure

The final `Assert.assertFalse()` was temporarily replaced
with `Assert.assertTrue()`.

The expected assertion failure occurred in
`WebFormTest.verifyRadioButtonSelection()` at line 39.

The first radio button was correctly deselected after the
second radio button was selected. The intentionally incorrect
assertion expected the opposite Boolean state.

The original `Assert.assertFalse()` was restored and
subsequently confirmed through committed source inspection.

#### Post-restoration reproducibility verification

Five consecutive successful Maven executions were manually
reported after restoring the correct assertion.

| Metric | Result |
|---|---|
| Consecutive successful Maven runs | 5 |
| Tests per execution | 4 |
| Successful individual test executions | 20 |
| Failures | 0 |
| Latest Maven total time | 4.521 s |

Individual timings for the preceding four successful recovery
runs were not recorded in this checkpoint.

Automatic browser initialization and cleanup were manually
observed during successful executions.

### Independently verified evidence

The agent inspected the committed source code and retained
execution reports using read-only operations.

Reports inspected:

- `target/surefire-reports/TestSuite.txt`
- `target/surefire-reports/TEST-TestSuite.xml`
- `target/surefire-reports/testng-results.xml`

Latest retained reports dated December 16, 2026:

| Metric | Result |
|---|---|
| Tests run | 4 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Surefire suite duration | 3.323 s |

TestNG lifecycle verification:

| Test method | setUp() | Test | tearDown() |
|---|---|---|---|
| `verifyBasicCalculation()` | N/A | PASS | N/A |
| `verifyPageTitle()` | PASS | PASS | PASS |
| `verifyRadioButtonSelection()` | PASS | PASS | PASS |
| `verifySuccessfulFormSubmission()` | PASS | PASS | PASS |

All three browser test methods completed their inherited
setup and cleanup methods successfully.

The two test methods within WebFormTest each received a
separate browser lifecycle through BaseTest.

Source inspection confirmed:

- Both approved radio button locators.
- Selenium `isSelected()` state retrieval.
- All four Boolean assertions and descriptive messages.
- Restoration of the final `assertFalse()` at line 39.
- Preservation of the existing form submission test.
- Unchanged browser lifecycle and Maven configuration.

The retained reports confirm the latest successful execution.
Earlier runs, controlled failure and visual browser observations
were manually reported.

### Known limitations and unresolved warnings

- Five consecutive successful runs provide reproducibility
  evidence. Absolute stability is not guaranteed.
- Reverse radio selection, from the second radio button
  back to the first, is not covered.
- Keyboard-based radio button interaction is not covered.
- The SLF4J provider warning remains unresolved.
- The CDP 159/158 compatibility warning remains unresolved.
- Parallel execution remains unsupported.
- Functional tests depend on an external demonstration website.

Both runtime warnings were independently confirmed in the
latest retained Surefire XML report and remained non-blocking.

### Git checkpoint

Verified through read-only Git repository inspection.

| Property | Value |
|---|---|
| Commit | `7647795` |
| Branch | `main` |
| Date | 2026-12-16 18:54:40 PT |
| Message | `Add radio button selection and mutual exclusivity test` |
| Files changed | 2 |
| Insertions | 34 |
| Deletions | 0 |

Committed files:

- `WebFormPage.java` — two locators and three methods added.
- `WebFormTest.java` — one functional test method added.

Previous commit `9b24840` documents Checkpoint 006.

### Repository status

Snapshot taken before Checkpoint 007 was appended.

- Current branch: `main`.
- Current HEAD: `7647795`.
- Working tree clean.
- No staged, unstaged or untracked changes observed.

No builds or tests were executed by the agent during this
checkpoint preparation.

### Engineering lessons and acquired skills

- Inspect radio button groups and verify locator uniqueness.
- Distinguish default HTML attributes from current UI state.
- Retrieve Boolean selection states using `isSelected()`.
- Apply TestNG `assertTrue()` and `assertFalse()` assertions.
- Write descriptive assertion failure messages.
- Verify initial conditions and resulting state transitions.
- Validate mutual exclusivity between related controls.
- Reuse existing page objects for additional functional coverage.
- Maintain independent browser lifecycles across multiple
  test methods within the same class.
- Validate assertions through controlled failures and recovery.
- Expand functional coverage without unnecessary architecture.

## Checkpoint 008 — December 17, 2026 (Pacific Time)

**GitHub Readiness, Privacy-Safe History Migration and First Remote Publication**

**Status:** All twelve historical commits reconstructed with
GitHub noreply attribution and verified against the original
archive. Four tests passing. Preventive ignore rules committed.
First push to the private GitHub repository completed and
remote branch synchronization independently verified.

### Publication readiness and privacy audit

Following Checkpoint 007, the initial publication review
identified personal email addresses in historical Git metadata.
Changing the identity for future commits would leave those
addresses in the existing history.

The project owner retained `eloria-test-automation` as a
separate local archive and selected an independent repository
for reconstruction and continued development.

The publication repository uses a repository-local GitHub
noreply identity with `user.useConfigOnly` enabled. The local
identity takes precedence over the global placeholder values.
The migration preserved author attribution while replacing
historical author and committer email addresses.

### Independent history reconstruction

All twelve commits were reconstructed in chronological order.
Read-only inspection confirmed the following migration baseline.

| Property | Original archive | Publication repository |
|---|---|---|
| Local repository | `eloria-test-automation` | `eloria-test-automation-github` |
| Branch | `main` | `main` |
| HEAD at migration | `57b1f32` | `51f0ba9` |
| Commits | 12 | 12 |
| Working tree | Clean | Clean |
| Configured remotes | None | None |

The agent compared the Git tree identifiers of corresponding
commits in chronological order. All 12 pairs matched, with
zero mismatches. This confirmed preservation of tracked file
contents, directory structure and file modes at every revision.
The comparison was repeated successfully after publication.

Development continued in `eloria-test-automation-github`.
The original archive remained clean at `57b1f32` without a
configured remote.

### Historical commit references

Commit references in Checkpoints 001 through 007 correspond
to the original archive. They remain unchanged to preserve
the historical record.

Git commit identifiers depend on author and committer metadata
and parent commit identifiers. Replacing the email addresses
changed commit identifiers throughout the reconstructed
history even though the corresponding Git trees matched.

| Historical milestone | Original archive | Publication repository |
|---|---|---|
| Radio button selection and mutual exclusivity test | `7647795` | `fc084e9` |
| Checkpoint 007 documentation | `57b1f32` | `51f0ba9` |

From Checkpoint 008 onward, commit references refer to the
active publication repository unless identified as archive
references.

### Manual regression verification

The project owner manually executed the Maven test lifecycle
in the reconstructed repository on December 17, 2026, at
06:44:42 PT. The owner reported BUILD SUCCESS, a total Maven
time of 12.341 s and three visually confirmed browser opening
and closing cycles.

### Independently verified regression evidence

The agent inspected the retained execution reports for the
same run using read-only operations.

- `target/surefire-reports/TestSuite.txt`
- `target/surefire-reports/TEST-TestSuite.xml`
- `target/surefire-reports/testng-results.xml`

| Metric | Result |
|---|---|
| Tests run | 4 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Surefire suite duration | 5.101 s |

The Surefire counts agreed with the manually reported results.
TestNG recorded a separate successful setup and cleanup pair
for each browser test.

| Test method | setUp() | Test | tearDown() |
|---|---|---|---|
| `verifyBasicCalculation()` | N/A | PASS | N/A |
| `verifyPageTitle()` | PASS | PASS | PASS |
| `verifyRadioButtonSelection()` | PASS | PASS | PASS |
| `verifySuccessfulFormSubmission()` | PASS | PASS | PASS |

The agent did not execute builds or tests during verification.
The runtime warnings and coverage limitations documented in
Checkpoint 007 remain applicable.

### Preventive `.gitignore` improvements

The following rules were appended without duplicating
existing exclusions.

```gitignore
# Local environment and credentials
.env
.env.*
!.env.example
local.properties
credentials.json

# Private keys and certificates
*.key
*.pem
*.p12
*.pfx
id_rsa
id_ed25519
```

The agent verified each exclusion using `git check-ignore`
with `--no-index` and hypothetical paths. No sensitive files
were created. The `!.env.example` exception kept a sanitized
configuration template eligible for tracking.

### Git checkpoint

Read-only inspection confirmed that `.gitignore` was the only
modified tracked file before the commit and the only file
included in the commit.

| Property | Value |
|---|---|
| Commit | `aa9299b` |
| Parent | `51f0ba9` |
| Branch | `main` |
| Date | 2026-12-17 06:53:39 PT |
| Message | `Strengthen ignore rules for local credentials and private keys` |
| Files changed | 1 |
| Insertions | 16 |
| Deletions | 1 |

The single deletion in the diff reflects the addition of a
missing newline after the existing `.idea/` rule. Its behavior
was preserved. Java sources, Maven configuration and the
engineering log remained unchanged.

### Private GitHub repository and HTTPS configuration

The project owner manually created an empty private GitHub
repository to accept the reconstructed history. Human review
of the GitHub interface confirmed its initial state and
visibility. The owner handled HTTPS authentication.

Local Git inspection confirmed that `origin` was the only
remote and that its effective fetch and push URLs both
resolved to the following destination.

```text
https://github.com/DanZas13/eloria-test-automation.git
```

No embedded credentials, URL rewrite rules, unexpected
push settings or active pre-push hook were found.

### Final pre-push audit

The agent inspected the reachable commit metadata, messages,
historical filenames and tracked contents before publication.

| Verification area | Result |
|---|---|
| Branch and HEAD | `main` at `aa9299b` |
| Working tree | Clean |
| Tracked files | 9 |
| Reachable commits | 13 |
| Distinct historical file contents | 21 |
| Approved noreply author addresses | 13/13 |
| Approved noreply committer addresses | 13/13 |

The review detected no personal email addresses, credentials,
secrets, confidential project data or unintended generated
files. Author names remain visible in Git metadata.

Pattern searches and content review cannot guarantee detection
of every sensitive value. Ignore rules protect against accidental
addition of matching untracked files. They do not remove
content already committed to history.

The audit identified no publication blockers within its scope.
The first push remained subject to explicit human approval.

### First remote publication

Following approval, the project owner manually executed the
first push from the active development repository.

```bash
git push -u origin main
```

The owner reported that Git transferred 86 objects, created
the remote `main` branch and configured local `main` to track
`origin/main`. The successful push demonstrated authenticated
write access to the private repository.

### Manual post-push verification

Human review of the GitHub repository screenshot confirmed
the following observations.

| Property | Observed value |
|---|---|
| Owner | `DanZas13` |
| Repository | `eloria-test-automation` |
| Visibility | Private |
| Branch | `main` |
| Commit count | 13 |
| Latest commit | `aa9299b` |
| Expected project structure | Visible |
| Contributor attribution | `DanZas13` |

### Independently verified post-push evidence

The local `origin/main` reflog recorded an update by push on
December 17, 2026, at 16:26:33 PT.

The agent queried the actual GitHub branch reference using
the authorized read-only command.

```bash
git ls-remote origin refs/heads/main
```

Git returned the following reference without initiating a
new interactive authentication flow.

```text
aa9299bacf4be4de4be0c8507a925e5d0326fce1    refs/heads/main
```

The full identifier matched local `HEAD`, local `main` and
the remote-tracking reference `origin/main`. The query
verified the remote branch tip. Repository visibility and
contributor attribution were verified through human review.

### Repository status

Snapshot taken after the first push and before Checkpoint 008
was appended.

| Property | Value |
|---|---|
| Active repository | `eloria-test-automation-github` |
| Current branch | `main` |
| Current HEAD | `aa9299b` |
| Upstream | `origin/main` |
| Remote main branch | `aa9299b` |
| Commits | 13 |
| Tracked files | 9 |
| Commits ahead / behind | 0 / 0 |
| Working tree | Clean |

No staged, unstaged or untracked changes were observed.

### Engineering lessons and acquired skills

- Audit reachable history and tracked content before connecting
  a project to a publication remote.
- Configure repository-local noreply attribution and verify
  both author and committer addresses across every revision.
- Distinguish commit attribution from remote authentication.
- Preserve an independent archive when reconstructing history.
- Explain how metadata and parent references affect commit
  identifiers and document equivalent historical milestones.
- Compare Git trees in chronological order to verify each
  reconstructed snapshot.
- Validate a migrated project through regression execution
  and independent inspection of retained test reports.
- Test ignore patterns and exceptions with hypothetical paths
  and review previously tracked content separately.
- Inspect effective HTTPS destinations, URL rewrites and push
  settings before authorizing publication.
- Establish upstream tracking with `git push -u` and distinguish
  local branches from remote-tracking references.
- Query the remote branch directly with `git ls-remote` to
  verify synchronization without updating local references.
- Separate human observations from independently verified
  evidence and retain explicit approval for history migration
  and remote publication.

## Checkpoint 009 — December 17, 2026 (Pacific Time)

**Aviation Flight Search Automation and Controlled Failure Verification**

**Status:** AV-001 added Boston-to-London flight search coverage.
The controlled failure isolated a reversed route expectation.
Exact source restoration and two successful regressions followed.
The implementation was committed and published to GitHub.

### Application exploration and test design

Manual browser exploration and independent DOM inspection of
[BlazeDemo](https://blazedemo.com/) confirmed native departure
and destination selectors named `fromPort` and `toPort`.
Selecting Boston and London and submitting Find Flights sent
a POST request to `/reserve.php`.

The results page displayed a directional heading and a table
with a selection control, flight number, airline, departure
time, arrival time and price in each row. AV-001 verifies the
search results without choosing a flight or entering checkout.

### Page Object Model implementation

The implementation reused the existing `BaseTest` browser
lifecycle and added three files under `src/test/java/com/eloria/`.

- `pages/FlightSearchPage.java` opens BlazeDemo, selects each
  city by visible text using Selenium `Select` and returns a
  `FlightResultsPage` after submitting the search.
- `pages/FlightResultsPage.java` reads the heading and column
  labels. It extracts direct cells and the selection control
  relative to each displayed row. An immutable nested Java
  `Flight` record preserves the cell count, displayed values
  and button state. The test receives an unmodifiable list
  without references to Selenium elements.
- `tests/FlightSearchTest.java` defines the route and evaluates
  the business requirements using TestNG assertions.

Ten-second explicit waits synchronize on interactive search
controls and visible results elements. The test evaluates
the returned data immediately after the page is ready.

### AV-001 acceptance criteria

The test constructs the expected labels from the departure
and destination variables and compares the complete text after
stripping surrounding whitespace.

| Element | Expected text |
|---|---|
| Route heading | `Flights from Boston to London:` |
| Departure column | `Departs: Boston` |
| Arrival column | `Arrives: London` |

The test requires at least one displayed flight. For each
displayed row it verifies six cells, a positive numeric flight
identifier, a non-blank airline and a visible, enabled
`Choose This Flight` button. It checks the displayed dollar
format before parsing the amount with `BigDecimal` and
requiring a value greater than zero.

Row-level failures identify the one-based row number.
Missing cells and controls remain detectable during validation.
No fixed inventory count, airline, flight number or fare is
required.

### Manual execution history

The project owner ran Maven four times on December 17, 2026.
All completion times are Pacific Time. Each run had zero
errors and zero skipped tests.

| Execution | Time | Passed | Failed | Surefire | Maven total | Build |
|---|---|---:|---:|---:|---:|---|
| Initial regression | 17:46:54 | 5 | 0 | 11.90 s | 21.211 s | SUCCESS |
| Controlled negative verification | 18:02:49 | 4 | 1 | 6.618 s | 8.570 s | FAILURE |
| Recovery regression | 18:50:07 | 5 | 0 | 7.994 s | 9.866 s | SUCCESS |
| Stability confirmation | 18:56:35 | 5 | 0 | 6.200 s | 7.344 s | SUCCESS |

Maven totals and build outcomes came from the owner's console
observations. The owner also saw four browser sessions during
the initial run, including the BlazeDemo search.

The agent inspected the initial and controlled failure reports
before later runs replaced them. The recovery results were
manually reported. The retained reports cover the final run.

### Controlled assertion failure and restoration

Only the expected heading expression in `FlightSearchTest.java`
was temporarily reversed. The search still submitted Boston
as the departure and London as the destination.

Surefire and TestNG recorded the following failure in
`verifyFlightSearchFromBostonToLondon()` at
`FlightSearchTest.java:25`.

```text
java.lang.AssertionError: AV-001: Route heading expected [Flights from London to Boston:] but found [Flights from Boston to London:]
```

All four existing tests passed. TestNG recorded four successful
setup and cleanup pairs, including `tearDown()` after AV-001
failed. The failed heading assertion stopped AV-001 before
its header and row checks.

The temporary SHA-256 fingerprint matched before restoration.
Restoring only the expected heading expression reproduced the
original file byte-for-byte. Both page object fingerprints
remained unchanged.

| `FlightSearchTest.java` state | SHA-256 |
|---|---|
| Original and restored | `E0D1A0F57AED2A1D2121F8FD1608BB1F6457247631D85E6AFEE8CB0CAD21EC26` |
| Temporary reversal | `714A50DADA5760561EFDE03C1C2EB81C774FA6BEF0181E2EF1C475D5CF8D552F` |

### Independently verified final regression evidence

The agent inspected `TestSuite.txt`, `TEST-TestSuite.xml` and
`testng-results.xml` under `target/surefire-reports/`.

| Test method | setUp() | Test | tearDown() | Surefire |
|---|---|---|---|---:|
| `verifyBasicCalculation()` | N/A | PASS | N/A | 0.001 s |
| `verifyPageTitle()` | PASS | PASS | PASS | 0.314 s |
| `verifyFlightSearchFromBostonToLondon()` | PASS | PASS | PASS | 1.726 s |
| `verifyRadioButtonSelection()` | PASS | PASS | PASS | 0.386 s |
| `verifySuccessfulFormSubmission()` | PASS | PASS | PASS | 0.893 s |

The final suite completed in 6.200 s with five passing tests
and four successful browser lifecycle pairs. The older
`testng-failed.xml` was dated 18:02:49 PT and belonged to the
controlled failure. The reports do not establish the exact
number of flight rows processed or assertions executed.

### Known limitations and unresolved warnings

- The SLF4J provider warning and Selenium CDP 159/158
  compatibility warning remained non-blocking.
- Browser tests depend on the availability and markup of
  BlazeDemo and the Selenium demonstration website.
- AV-001 assumes BlazeDemo's six-column layout, numeric
  identifiers and dollar prices with up to two decimal places.
- Coverage is limited to one route. Flight times, empty-result
  handling, flight selection and purchase behavior remain
  outside this test.

### Git checkpoint

| Property | Value |
|---|---|
| Implementation commit | `7cf4041` |
| Parent | `3d8f021` — Checkpoint 008 documentation |
| Date | 2026-12-17 19:08:51 PT |
| Message | `Add AV-001 flight search and results verification for Boston to London` |
| Changes | 3 new Java files, 172 insertions, 0 deletions |

### Repository status

Human review of the push output and `git ls-remote` result
confirmed publication to the private GitHub repository and
remote `main` at `7cf4041`.

Independent local inspection found an `origin/main` reflog
entry recording an update by push at 19:26:56 PT. Before this
checkpoint was appended, local `main` and its upstream
`origin/main` both pointed to `7cf4041` with 15 commits,
zero commits ahead or behind and a clean working tree.

### Engineering lessons and acquired skills

- Verify route direction across the heading and both column
  labels using the same inputs as the search.
- Separate page readiness waits from business assertions.
- Extract row data into immutable records and retain displayed
  values for actionable failure messages.
- Validate currency syntax before comparing decimal amounts.
- Isolate an assertion failure by changing only the expectation
  and verify cleanup through TestNG configuration results.
- Use file fingerprints to confirm exact restoration and
  distinguish retained execution evidence from earlier runs.

## Checkpoint 010 — December 18, 2026 (Pacific Time)

**Aviation Flight Selection and Purchase Page Navigation**

**Status:** AV-002 extended the Boston-to-London workflow through
flight selection and purchase form inspection. The controlled
URL failure was isolated to AV-002. All six tests passed after
exact source restoration. The implementation was published to
GitHub in `aedce47`.

### Test design and coverage boundary

AV-001 verifies search results. AV-002 independently searches
the same route, selects an available flight and checks that
the purchase page is ready for passenger input. Each test uses
its own browser session through `BaseTest`.

Manual Chrome DevTools investigation found that two distinct
flight selections produced different request payloads but
identical flight details in the returned HTML. The discrepancy
is documented in [BD-001](docs/defects/BD-001-flight-selection-data-mismatch.md).
AV-002 checks navigation and control availability. It makes
no assertion that the purchase summary matches the selection.

### Page Object Model and flight selection

- `FlightSelectionTest.java` reuses `FlightSearchPage` and the
  immutable `Flight` records from `FlightResultsPage`. It filters
  displayed flights in order, retaining those with a non-blank
  number and a visible, enabled selection button. It chooses the
  second eligible flight when possible and the only eligible
  flight otherwise.
- `FlightResultsPage.java` adds `chooseFlightByNumber()`. It
  requires exactly one displayed row with the selected number
  and exactly one matching button within that row. After waiting
  for clickability, it checks the button's nearest ancestor row
  and reads its flight number again. A mismatch stops the click.
  A successful click returns a `PurchasePage`.
- `PurchasePage.java` waits up to ten seconds for the form
  targeting `/confirmation.php` to become visible. It exposes
  the current URL and the state of the passenger name field
  and purchase button. It provides no data entry or submission
  methods.

### AV-002 assertions

Before selection, the test compares the full route heading
with the heading derived from the search inputs. It requires
at least one displayed flight and at least one eligible flight.

After selection, it checks the exact URL
`https://blazedemo.com/purchase.php` and separately verifies
that the name field and `Purchase Flight` button are each
visible and enabled. The selected flight number appears in
the assertion diagnostics. The form readiness wait is
independent of the expected URL.

### Manual execution history

The project owner ran Maven three times on December 18, 2026.
All completion times are Pacific Time. All three runs had
zero errors and zero skipped tests.

| Execution | Time | Passed | Failed | Surefire | Maven total |
|---|---|---:|---:|---:|---:|
| Initial regression | 15:26:38 | 6 | 0 | 9.456 s | 19.358 s |
| Controlled negative verification | 15:36:30 | 5 | 1 | 7.207 s | 9.265 s |
| Recovery regression | 15:48:58 | 6 | 0 | 7.724 s | 9.671 s |

Maven totals were manually reported. The agent inspected
the initial and controlled failure reports before subsequent
runs replaced them. The retained suite reports cover recovery.

### Controlled assertion failure and exact restoration

Only the expected URL at `FlightSelectionTest.java:45` changed
temporarily from `/purchase.php` to `/reserve.php`. Surefire
and TestNG recorded the following failure in
`verifyFlightSelectionAndPurchasePageNavigation()`.

```text
java.lang.AssertionError: AV-002: Flight 234 - unexpected purchase page URL expected [https://blazedemo.com/reserve.php] but found [https://blazedemo.com/purchase.php]
```

The diagnostic identified flight 234 and the correct purchase
URL. The other five tests passed, including AV-001. All five
browser lifecycle pairs completed successfully. TestNG recorded
an 87 ms `tearDown()` after the AV-002 failure.

The source sequence indicates that the route and availability
checks passed before the URL assertion stopped execution.
The four subsequent control checks were therefore not reached.
The reports do not identify which selection branch ran.

The temporary file matched its recorded SHA-256 before the
edit. Restoring the URL increased the file size by one byte
and reproduced the original fingerprint. Both page object
fingerprints remained unchanged throughout restoration.

| `FlightSelectionTest.java` state | Bytes | SHA-256 |
|---|---:|---|
| Temporary URL | 2,499 | `459DED015080CF59487F3D4DAB44DC7334D3F4B45B7854F239D323AB9BD716D8` |
| Original and restored | 2,500 | `E96B2692C60D16A83235C20A9BB53BCD220E08C079DF2A994EDF6695AE9A9C69` |

### Independently verified recovery evidence

The agent inspected `TestSuite.txt`, `TEST-TestSuite.xml` and
`testng-results.xml` under `target/surefire-reports/`.
All three files were dated December 18, 2026, at 15:48:58 PT.

| Test method | setUp() | Test | tearDown() | Surefire |
|---|---|---|---|---:|
| `verifyBasicCalculation()` | N/A | PASS | N/A | 0.001 s |
| `verifyPageTitle()` | PASS | PASS | PASS | 0.466 s |
| `verifyFlightSearchFromBostonToLondon()` | PASS | PASS | PASS | 1.357 s |
| `verifyFlightSelectionAndPurchasePageNavigation()` | PASS | PASS | PASS | 1.581 s |
| `verifyRadioButtonSelection()` | PASS | PASS | PASS | 0.441 s |
| `verifySuccessfulFormSubmission()` | PASS | PASS | PASS | 0.554 s |

All five browser setup and cleanup pairs passed. The older
`testng-failed.xml` at 15:36:30 PT belongs to the controlled
failure run.

### Known limitations and unresolved warnings

- Selection depends on BlazeDemo's table layout and a unique
  displayed flight number. Duplicate matches stop the test.
- The exact URL and form locators depend on the demo site's
  navigation and markup. Network payloads, passenger data,
  payment and purchase confirmation are outside AV-002.
- The existing SLF4J provider and Selenium CDP 159/158
  compatibility warnings remained non-blocking.

### Git checkpoint

| Property | Value |
|---|---|
| Implementation commit | `aedce47` |
| Parent | `aad7640` — Checkpoint 009 documentation |
| Date | 2026-12-18 15:51:26 PT |
| Message | `Add AV-002 flight selection and purchase page navigation verification` |
| Changes | 1 modified and 2 new Java files, 134 insertions, 0 deletions |

### Repository status

The project owner confirmed the GitHub push. The local
`origin/main` reflog recorded an update by push at 15:53:06 PT.
Before the documentation changes, local `main` and its
remote-tracking reference `origin/main` both pointed to
`aedce47` with 17 commits and a clean working tree.

### Engineering lessons and acquired skills

- Choose a flight from eligible rows in display order and
  verify the owning row immediately before clicking.
- Separate page readiness from the navigation assertion so
  an incorrect expectation produces a useful URL comparison.
- Compare submitted values with returned HTML when investigating
  discrepancies across pages. Record the evidence separately
  from any hypothesis about the cause.

## Checkpoint 011 — December 18, 2026 (Pacific Time)

**Purchase Page Total Cost Verification Using BigDecimal**

**Status:** AV-003 verified that the displayed total equals the
displayed price plus fees and taxes. The test detected a
deliberate one-cent discrepancy. All seven tests passed after
exact source restoration. The implementation was published
to GitHub in `6334503`.

### Test design and monetary extraction

`PurchaseTotalCostTest.java` runs independently through the
existing `BaseTest` browser lifecycle. It uses `FlightSearchPage`
to search from Boston to London and `FlightResultsPage` to
select the first displayed flight with a non-blank number and
a visible, enabled selection button.

The three monetary values appear outside the purchase form.
`PurchasePage.java` uses the existing ten-second explicit wait
to locate each visible paragraph by its label at page scope.

| Page method | Displayed label |
|---|---|
| `getPriceText()` | `Price:` |
| `getFeesAndTaxesText()` | `Arbitrary Fees and Taxes:` |
| `getTotalCostText()` | `Total Cost:` |

The shared `displayedAmount()` helper reads the paragraph's
visible text, checks the expected prefix and removes only that
label and surrounding whitespace. Reading the entire paragraph
keeps total extraction independent of the nested `<em>` tag.

### Decimal validation and arithmetic verification

The TestNG test validates each value before constructing a
`BigDecimal` directly from its text. It accepts non-negative
integers and decimals with one or two fractional digits.
Price and total must be positive. Fees and taxes may be zero.

```java
BigDecimal expectedTotal = price.add(feesAndTaxes);
```

The assertion uses `displayedTotal.compareTo(expectedTotal) == 0`
for exact numerical equality across decimal scales. It uses no
fixed fare, rounding tolerance or floating-point conversion.
The failure message includes both operands, the calculated
total and the displayed total.

### Manual execution history

The project owner ran Maven three times on December 18, 2026.
All completion times are Pacific Time. Each run had zero
errors and zero skipped tests.

| Execution | Time | Passed | Failed | Surefire | Maven total |
|---|---|---:|---:|---:|---:|
| Initial regression | 16:23:53 | 7 | 0 | 10.97 s | 13.227 s |
| Controlled negative verification | 16:29:48 | 6 | 1 | 10.58 s | Not recorded |
| Recovery regression | 18:42:39 | 7 | 0 | 10.14 s | 21.405 s |

Maven totals were manually reported. The agent inspected the
initial and controlled failure reports before later executions
replaced them. The retained suite reports cover recovery.

### Controlled one-cent failure and exact restoration

The experiment temporarily added `new BigDecimal("0.01")` to
the expected sum. The displayed price of 400 and fees and taxes
of 514.76 correctly summed to 914.76. The adjustment raised
the test expectation to 914.77.

Surefire and TestNG recorded the following failure in
`verifyPurchasePageTotalCost()` at `PurchaseTotalCostTest.java:43`.

```text
java.lang.AssertionError: AV-003: Price 400 + fees and taxes 514.76 gives a calculated total of 914.77, but the displayed total was 914.76 expected [true] but found [false]
```

Only AV-003 failed. The other six tests passed, including
AV-001 and AV-002. TestNG recorded six successful browser
setup and cleanup pairs, including an 88 ms `tearDown()`
after the assertion failure.

The temporary SHA-256 matched before restoration. Removing
the one-cent adjustment restored the original calculation
and reproduced the complete pre-experiment file byte-for-byte.

| `PurchaseTotalCostTest.java` state | SHA-256 |
|---|---|
| Temporary adjustment | `677CBBF68B0EAAA37C4E4BD37908B5EC8243F5211A3F36E4406BC8C53FFF86FB` |
| Original and restored | `C3E94F0BA9C905F179ADF59123E30254DC4AE9ECC391A0EDA2624534AB3E7720` |

### Independently verified recovery evidence

The agent inspected `TestSuite.txt`, `TEST-TestSuite.xml` and
`testng-results.xml` under `target/surefire-reports/`.
All three files were dated December 18, 2026, at 18:42:39 PT.

| Test method | setUp() | Test | tearDown() | Surefire |
|---|---|---|---|---:|
| `verifyBasicCalculation()` | N/A | PASS | N/A | 0.000 s |
| `verifyPageTitle()` | PASS | PASS | PASS | 0.318 s |
| `verifyFlightSearchFromBostonToLondon()` | PASS | PASS | PASS | 1.169 s |
| `verifyFlightSelectionAndPurchasePageNavigation()` | PASS | PASS | PASS | 1.387 s |
| `verifyPurchasePageTotalCost()` | PASS | PASS | PASS | 1.383 s |
| `verifyRadioButtonSelection()` | PASS | PASS | PASS | 0.402 s |
| `verifySuccessfulFormSubmission()` | PASS | PASS | PASS | 0.642 s |

All six browser lifecycle pairs passed. The older
`testng-failed.xml` at 16:29:48 PT belongs to the controlled
failure run.

### Coverage limitations and unresolved warnings

- [BD-001](docs/defects/BD-001-flight-selection-data-mismatch.md)
  remains open. A purchase summary can be internally consistent
  even when it describes a different flight. AV-003 does not
  compare the purchase price with the selected results row or
  independently validate the fee schedule.
- Extraction assumes BlazeDemo's English labels and plain
  decimal amounts. No passenger or payment data was entered
  and no purchase was submitted.
- The SLF4J provider and Selenium CDP 159/158 compatibility
  warnings remained non-blocking.

### Git checkpoint

| Property | Value |
|---|---|
| Implementation commit | `6334503` |
| Parent | `4c35547` — Checkpoint 010 and BD-001 documentation |
| Date | 2026-12-18 18:45:20 PT |
| Message | `Add AV-003 purchase total cost verification using BigDecimal` |
| Changes | 1 modified and 1 new Java file, 77 insertions, 1 deletion |

### Repository status

The project owner confirmed publication to GitHub. The local
`origin/main` reflog recorded an update by push at 18:45:41 PT.
Before this checkpoint was appended, local `main` and
`origin/main` both pointed to `6334503` with 19 commits and
a clean working tree.

### Engineering lessons and acquired skills

- Locate displayed amounts by their labels and preserve the
  original numeric text for format validation.
- Construct decimal values from strings and compare monetary
  amounts by numerical value across different scales.
- Introduce a one-cent change to the expected sum to verify
  that the assertion detects the smallest supported difference.
- Distinguish internal arithmetic consistency from correctness
  of the underlying flight and fare data.

## Checkpoint 012 — December 19, 2026 (Pacific Time)

**Passenger Information Form Verification**

**Status:** AV-004 verified passenger field mapping, entry and
retention on the purchase page without payment interaction or
submission. A controlled City/State locator swap was detected
by the accessible name check before any data was entered. All
eight tests passed after restoration. The implementation was
committed in `63e970c`.

### Test design and coverage boundary

`PassengerInformationTest.java` runs independently through the
existing `BaseTest` browser lifecycle. It searches Boston to
London with `FlightSearchPage` and selects the first displayed
flight with a non-blank number and a visible, enabled selection
button through `FlightResultsPage.chooseFlightByNumber()`.

Payment controls, the Remember Me option and the Purchase Flight
button are not used. No purchase was submitted.

### Verified field mappings and synthetic data

The project owner confirmed the field mappings before
implementation.

| Field | Locator ID | Expected label | Synthetic value |
|---|---|---|---|
| Name | `inputName` | `Name` | `Test Passenger` |
| Address | `address` | `Address` | `100 Example Street` |
| City | `city` | `City` | `Boston` |
| State | `state` | `State` | `MA` |
| Zip Code | `zipCode` | `Zip Code` | `02108` |

The ZIP code remains a `String` to preserve the leading zero.

### Page Object Model extension

`PurchasePage.java` adds a public `PassengerField` enum and an
immutable `PassengerDetails` record. A private map associates
each field with its `By.id` locator. The test class receives no
Selenium locators or elements.

| Method | Responsibility |
|---|---|
| `isFieldVisible(field)` | Visible state |
| `isFieldEnabled(field)` | Enabled state |
| `isFieldEditable(field)` | Enabled and DOM property `readOnly` not true |
| `getFieldAccessibleName(field)` | Computed accessible name |
| `getFieldValue(field)` | Current value through `getDomProperty("value")` |
| `enterPassengerDetails(details)` | Enter all five values, then Tab out of Zip Code |
| `getPassengerDetails()` | Read all five current values |
| `isPurchaseFormDisplayed()` | Purchase form still displayed |

Inputs are located within the existing purchase form. Existing
AV-002 and AV-003 methods remain unchanged.

### AV-004 assertions

Before entry, the test checks every field in turn. Each must be
visible, enabled, editable and empty. Its accessible name must
equal the expected visible label. A locator that points to the
wrong input fails before typing.

After all five values are entered and focus leaves Zip Code,
the test reads every current value and asserts each field
separately. Each failure message names the field and includes
the expected and actual values. A final assertion requires the
purchase form to remain displayed.

An unchanged page does not prove that no network request
occurred. Network activity was not captured by the test.

### Manual execution history

The project owner ran Maven three times on December 19, 2026.
Each run had zero errors and zero skipped tests.

| Execution | Passed | Failed | Build |
|---|---:|---:|---|
| Initial regression | 8 | 0 | SUCCESS |
| Controlled locator swap | 7 | 1 | FAILURE |
| Recovery regression | 8 | 0 | SUCCESS |

Times for the initial regression and Maven totals were not
recorded in this checkpoint.

### Controlled locator swap and restoration

Only two mappings in `PurchasePage.java` changed temporarily.
`CITY` pointed to `By.id("state")` and `STATE` pointed to
`By.id("city")`. Assertions and test data remained unchanged.

The agent inspected the retained reports before the recovery
run replaced them. TestNG recorded the failure in
`verifyPassengerInformationEntry()` at 16:13:17 PT.

```text
java.lang.AssertionError: AV-004: Flight 43 - CITY field accessible name does not match its visible label expected [City] but found [State]
```

The accessible name check stopped the test during pre-entry
field verification. No passenger data was typed and the value
assertions were not reached. Only AV-004 failed.

Both original mappings were then restored:
`CITY` → `By.id("city")` and `STATE` → `By.id("state")`.
No other changes were made during restoration. No file
fingerprints were recorded for this experiment.

### Independently verified recovery evidence

The agent inspected `TEST-TestSuite.xml` and `testng-results.xml`
under `target/surefire-reports/`. The suite ran from 16:15:53 to
16:16:05 PT on December 19, 2026.

| Metric | Result |
|---|---|
| Tests run | 8 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| TestNG suite duration | 12.220 s |
| AV-004 duration | 1.845 s |

### Known limitations and unresolved warnings

- [BD-001](docs/defects/BD-001-flight-selection-data-mismatch.md)
  remains open. AV-004 does not verify the flight summary.
- Label verification depends on each label being associated with
  its input. Field locators and labels depend on BlazeDemo markup.
- Tab moves focus to the next control. No payment value is entered.
- Network requests, server-side persistence and confirmation
  behavior remain outside AV-004.
- The SLF4J provider and Selenium CDP compatibility warnings
  were not re-examined in this checkpoint.

### Git checkpoint

| Property | Value |
|---|---|
| Implementation commit | `63e970c` |
| Date | 2026-12-19 |
| Changes | `PurchasePage.java` modified, `PassengerInformationTest.java` created |

### Engineering lessons and acquired skills

- Verify each locator against its accessible name to detect
  swapped field mappings before entering data.
- Use field-specific synthetic values so misplaced data is visible.
- Read current input values with `getDomProperty("value")`.
- Verify all values after the last entry and focus change.
- Expose field identity through enums and records while keeping
  locators private to the page object.
- Distinguish an unchanged page from proof of no server request.

## Checkpoint 013 — December 19, 2026 (Pacific Time)

**AV-005 — Data-Driven Multiple Routes Flight Search**

**Status:** AV-005 extended search coverage to three additional
routes through one parameterized test. All 11 test invocations
passed. The implementation was committed in `117bb9c`.

### Implementation

`MultipleRoutesTest.java` (51 insertions) extends `BaseTest` and
reuses `FlightSearchPage` and `FlightResultsPage` without changes.
A TestNG `@DataProvider` with `parallel = false` supplies the
routes to `verifyFlightSearchForRoute(departure, destination)`.
Each invocation receives its own browser session.

For each route, expectations are built from the parameters. The
test verifies the exact heading `Flights from {departure} to
{destination}:`, the labels `Departs: {departure}` and `Arrives:
{destination}`, at least one displayed flight, and at least one
with a non-empty number and a visible, enabled selection button.
Failure messages include AV-005 and both cities. No flight is
selected and no flight data is hardcoded.

### Independently verified execution evidence

The agent inspected `target/surefire-reports/testng-results.xml`.
The suite ran from 17:02:14 to 17:02:33 PT. Regression grew from
8 to 11 test invocations: 11 passed, 0 failures, 0 errors and
0 skipped. The Maven total time of 20.915 s was manually reported.

| AV-005 invocation | Result | Duration |
|---|---|---:|
| Boston to New York | PASS | 1.172 s |
| Mexico City to London | PASS | 1.144 s |
| Mexico City to New York | PASS | 1.375 s |

Each route ran exactly once with its own setup and cleanup pair.
A controlled failure was omitted because AV-005 reuses the
heading and column assertions already proven by AV-001.

### Engineering lessons

- Use a DataProvider to extend coverage without duplicating logic.
- Build expectations from parameters, not from page output.
- Name the route in failure messages to isolate failing data.
- Confirm parameterized invocations individually in TestNG reports.

## Checkpoint 014 — December 19, 2026 (Pacific Time)

**AV-006 — Flight Schedule Verification**

**Status:** AV-006 validated departure and arrival time formats
for every displayed Boston-to-London flight. All 12 tests passed.
The implementation was committed in `1432146`.

### Implementation

Two files changed, with 51 insertions and 2 deletions.

- `FlightResultsPage.java` adds `departureTime` and `arrivalTime`
  to the `Flight` record, read from zero-based cells 3 and 4 by the
  existing safe extraction. A missing cell yields a blank value.
  `readFlight()` remains the only construction site.
- `FlightScheduleTest.java` adds `verifyFlightScheduleTimes()`.

A hard assertion requires at least one displayed flight. A
method-local `SoftAssert` then checks both times in every row and
calls `assertAll()` after the loop. Null and blank values are
reported separately. Other values must match the complete trimmed
pattern `(?:0?[1-9]|1[0-2]):[0-5][0-9] (?:AM|PM)`. Failure messages
include AV-006, the one-based row, flight number, field and value.

Chronological comparison is excluded because the results page
provides no dates or time zones.

### Independently verified execution evidence

The agent inspected `target/surefire-reports/testng-results.xml`.
The suite ran from 17:46:30 to 17:46:50 PT. `verifyFlightScheduleTimes()`
ran exactly once and passed in 1.486 s. Regression totals were
12 passed, 0 failures, 0 errors and 0 skipped. The Maven total
time of 22.396 s was manually reported.

### Engineering lessons

- Extend a page object record when a test needs unexposed data.
- Use a hard assertion for preconditions and soft assertions to
  collect failures across rows.
- Always end soft assertion blocks with `assertAll()`.
- Validate the complete value, not a substring.
- Avoid chronological checks without dates or time zones.

## Checkpoint 015 — December 20, 2026 (Pacific Time)

**AV-007 — Lowest Fare Selection Verification**

**Status:** AV-007 selected the lowest Boston-to-London fare and
reached the purchase page. All 13 tests passed. The
implementation was committed in `a9eee07`.

### Implementation and safeguards

`LowestFareTest.java` (86 insertions) adds `verifyLowestFareSelection()`.
No existing files changed. It requires at least one displayed
flight and validates every price with the AV-001 dollar format,
`BigDecimal` parsing and a positive-value check. The minimum is
computed with `compareTo()` across all displayed flights, before
any eligibility filtering.

On ties, the first minimum-price flight with a non-blank number
unique among displayed rows and a visible, enabled button is
chosen. Otherwise the test fails, listing the lowest-fare rows,
and never falls back to a pricier flight. `chooseFlightByNumber()`
selects it; the `/purchase.php` URL and form visibility are verified.

Ties, duplicate numbers, invalid prices and the no-eligible-flight
failure are implemented safeguards only; the reports do not show
whether any occurred. Only the successful path was exercised.

### Independently verified execution evidence

The agent inspected `testng-results.xml` and `TEST-TestSuite.xml`
for the 14:50:09–14:51:56 PT run: 13 passed, 0 failed, 0 skipped,
Surefire suite duration 107.067 s. AV-007 ran once and passed in
2.956 s, or 3.411 s with `setUp()` (0.355 s) and `tearDown()`
(0.100 s). The Maven total of 1 min 56 s was manually reported.

### Performance observation

Durations rose across both demo sites compared with Checkpoint 014's
20.020 s suite. Examples: one `setUp()` took 14.800 s, AV-003 10.707 s,
AV-006 12.627 s and `verifyRadioButtonSelection()` 17.974 s. Network
instability is a possible cause but is unconfirmed. No timeouts changed.

### Coverage limitation

Purchase summary integrity is outside AV-007. BD-001 remains open
for future AV-009 coverage.

## Checkpoint 016 — December 20, 2026 (Pacific Time)

**AV-008 — Passenger Data Modification**

**Status:** AV-008 verified that individual passenger fields can be
replaced without affecting the others. All 14 tests passed. The
implementation was committed in `504b7aa`.

### Implementation

Two files changed, with 71 insertions. `PurchasePage.java` adds
`replacePassengerField(field, value)`, which reuses the private
`passengerInput()` lookup, clears the existing value, enters the
new value and presses TAB to trigger focus loss. Existing AV-004
methods are unchanged. `PassengerDataModificationTest.java` adds
`verifyPassengerDataModification()`.

After selecting a flight with the AV-004 approach, the test runs
three stages, each with independently defined expected values:

| Stage | Change | City | Zip Code |
|---|---|---|---|
| Initial entry | All five fields entered | `Cambridge` | `02139` |
| After City change | City only | `Boston` | `02139` |
| After Zip Code change | Zip Code only | `Boston` | `02108` |

Name `Test Passenger`, Address `100 Example Street` and State `MA`
stay unchanged. All five fields are asserted at every stage, giving
15 field-value assertions. Each message includes AV-008, the stage,
field, expected and actual values. ZIP codes stay strings, keeping
the leading zero. The purchase form must remain displayed. No
purchase was submitted.

### Independently verified execution evidence

The agent inspected `testng-results.xml` and `TEST-TestSuite.xml`
for the 15:23:01–15:24:05 PT run: 14 passed, 0 failures, 0 errors,
0 skipped, Surefire suite duration 64.204 s. AV-008 ran once and
passed in 13.548 s. AV-004 also passed, in 3.704 s. The Maven total
of 1 min 6 s was manually reported. Suite duration fell from 107.067 s
to 64.204 s despite one more test; the cause is not confirmed.

### Coverage limitations and lessons

- Leftover text or a change to the wrong field fails the exact
  checks. Values cleared and refilled by page scripts would not
  be detected. Initial emptiness is not re-checked in AV-008.
- Verify every field after each change, not only the changed one.
- Define expected values per stage, independent of UI output.

## Checkpoint 017 — December 20, 2026 (Pacific Time)

**AV-009 — Flight Selection Integrity and BD-001 Reproduction**

**Status:** AV-009 detected the BD-001 mismatch as designed. Both
diagnostic invocations failed. BD-001 is reproduced and remains open.
Regular regression stayed green. Commit `50b01fe`: 2 files, 109 insertions.

### Implementation and isolation

`PurchasePage.java` adds `getSummaryAirlineText()` and
`getSummaryFlightNumberText()`, which wait for their labeled paragraphs,
and `getSummaryRouteText()`, which returns `<route unavailable>` instead
of waiting. The route is used in diagnostics only; airport mapping stays
outside the assertions. `FlightSelectionIntegrityCheck.java` (group
`known-defect`) uses a non-parallel DataProvider for flights 43 and
9696. It requires exactly one eligible row and captures its `Flight`
record before `chooseFlightByNumber()`. A `SoftAssert` then compares
airline, flight number (optional alphabetic prefix) and base fare via
`BigDecimal.compareTo()`, followed by `assertAll()`.

The class name does not match Surefire's default include patterns, so
the regular suite excludes it without `pom.xml` changes. It runs
explicitly through the IntelliJ Maven configuration
`test -Dtest=FlightSelectionIntegrityCheck`.

### Execution evidence

Owner-reported: regular regression at 17:52:23 PT, 14 passed, 0 failures,
errors or skips, Surefire 76.40 s, Maven 01:17 min, BUILD SUCCESS. The
retained `TEST-TestSuite.xml` agrees (14 tests, 76.405 s). Diagnostic run
at 18:03:14 PT: 2 tests, 2 failures, 0 errors, 0 skipped, Maven 34.172 s,
BUILD FAILURE.

The agent verified the diagnostic run in `testng-results.xml` and
`TEST-com.eloria.tests.FlightSelectionIntegrityCheck.xml` (18:02:41–18:03:14 PT,
suite 32.737 s). Each invocation ran once and failed with `AssertionError`
from `assertAll()`, reporting three mismatches. All setup and teardown
passed. Summary route in both: `Your flight from TLV to SFO has been reserved.`

| Flight | Field | Expected (results row) | Actual (summary) | Duration |
|---|---|---|---|---:|
| 43 | Airline / Number / Fare | Virgin America / 43 / 472.56 | United / UA954 / 400 | 3.889 s |
| 9696 | Airline / Number / Fare | Aer Lingus / 9696 / 200.98 | United / UA954 / 400 | 14.217 s |

The failed results are the intended outcome: AV-009 succeeded as a defect
detector. They are still genuine test failures and must not be read as
passes. The check should pass only once BD-001 is fixed.

## Checkpoint 018 — December 21, 2026 (Pacific Time)

**AV-010 — Flight Search Route Modification**

**Status:** AV-010 verified that route information updates across
consecutive searches in one browser session. A simulated stale arrival
header was detected. All 15 tests passed after restoration. Commit
`2ace430`: 1 new Java file, 50 insertions.

### Implementation

`FlightSearchRouteModificationTest.java` adds
`verifyFlightSearchRouteModification()`, reusing `FlightSearchPage` and
`FlightResultsPage` without modification. One browser session runs three
searches: Boston to London, Boston to New York, then Mexico City to New
York. This changes the destination first, then the departure. A private
`searchAndVerify()` helper reopens the search page, selects both cities
and checks fresh results. Expectations come only from that stage's inputs.

Each stage asserts the exact heading, departure and arrival headers, at
least one displayed flight and at least one selectable numbered flight:
15 business assertions in total. Messages include AV-010, stage, route,
expected and actual values. Hard assertions fail fast, so later stages do
not run after a failure.

### Controlled stale arrival simulation

The arrival comparison temporarily substituted `Arrives: London` for the
actual header at stage 2. This was a simulated failure, not an
application defect; the browser still showed the correct header.
Previously verified in the 07:01 run: only AV-010 failed, at stage 2,
expecting `Arrives: New York` and finding `Arrives: London`, in 1.666 s
(setup 0.389 s, teardown 0.081 s). All browser lifecycle methods passed.
The original assertion was then restored exactly.

### Execution evidence

| Owner-reported run | Result | Surefire | Maven |
|---|---|---:|---:|
| 06:47:46 initial | 15/15 PASS | 30.79 s | 45.952 s |
| 07:01:43 controlled failure | 14/15 PASS, expected failure | — | 31.194 s |
| 07:07:06 recovery | 15/15 PASS | 35.08 s | 37.340 s |

Current XML (07:06:31–07:07:06 PT): `testng-results.xml` and
`TEST-TestSuite.xml` show 15 passed, 0 failures, 0 errors, 0 skipped,
Surefire 35.076 s. AV-010 ran once and passed in 2.810 s (setup 0.341 s,
teardown 0.093 s). `FlightSelectionIntegrityCheck` (AV-009) does not
appear, confirming its exclusion from the regular suite.

## Checkpoint 019 — December 21, 2026 (Pacific Time)

**AV-011 — Flight Selection HTTP POST Request Integrity**

**Status:** First Selenium DevTools network verification. AV-011 passed
for flights 43 and 9696. All 17 tests passed. Commit `65ccf7e`: 1 new
Java file, 306 insertions. No dependency, Page Object or `pom.xml` changes.

### Implementation

`FlightSelectionRequestIntegrityTest.java` uses a non-parallel DataProvider
(43, 9696, Boston to London). It captures the uniquely selectable `Flight`
before clicking; expectations come from the search inputs and that row.
Network capture uses the generic CDP `Command` and `Event` APIs, without
version-specific imports. Listeners are registered and `Network.enable`
is sent just before selection. Only Document POSTs to `/purchase.php` are
kept, storing request IDs and body data, never headers or cookies.

Matching Document responses are recorded independently and correlated by
`requestId` afterwards. Synchronized snapshots count every matching POST
event; the bounded 10 s wait stops on a duplicate or once one request and
its response are observed, after purchase page readiness. The body comes
from `postDataEntries`, `postData` or `Network.getRequestPostData`, and is
decoded as UTF-8 form data. Missing, extra or malformed requests and
bodies are hard capture failures. `fromPort`, `toPort`, `airline`, `flight`
and `price` are then soft-asserted as data mismatches; missing or duplicate
fields are reported per field and prices compare with `BigDecimal.compareTo()`.
An `AutoCloseable` capture clears listeners, disables Network and
disconnects the DevTools session; `BaseTest` still owns and quits the driver.

### Execution evidence

Owner-reported: `test-compile` BUILD SUCCESS in 1.699 s (20 source files);
regression BUILD SUCCESS, Surefire 32.82 s, Maven total 34.267 s.
Verified in `testng-results.xml` and `TEST-TestSuite.xml` (09:32:50–09:33:23
PT): 17 passed, 0 failures, 0 errors, 0 skipped, Surefire 32.823 s.

| Flight | setUp | Test | tearDown | Result |
|---|---:|---:|---:|---|
| 43 | 373 ms | 1385 ms | 87 ms | PASS |
| 9696 | 345 ms | 1390 ms | 90 ms | PASS |

### Interpretation and limitations

The browser sent request data matching the selected rows, while AV-009
showed the returned summary differs. BD-001 remains open; the server-side
root cause is not confirmed. Requests after the observation window are not
seen; legitimate redirects would count as duplicates. Capture failure paths
and duplicate detection were not exercised, and the body extraction path
used at runtime is unknown.

## Checkpoint 020 — December 21, 2026 (Pacific Time)

**Reusable Purchase Request Capture and AV-012 Same-Airline Flight Selection Integrity**

**Status:** Capture extracted without behavior change; AV-012 passed; its
controlled failure behaved as predicted. Commits: parent `e5eaba6`,
refactoring `3f13d05`, AV-012 `be0364b`. BD-001 remains open and unchanged.

### Phase 1 — Behavior-preserving extraction

`PurchaseRequestCapture` (package-private) now holds the AV-011 DevTools
capture and `decodeForm()`. AV-011 kept both invocations (43, 9696).
Owner-reported regression at 10:46:32 PT: 17/17 passed, Surefire 39.26 s,
Maven 41.833 s.

### Phase 2 — AV-012 implementation

`SameAirlineFlightSelectionTest` groups displayed rows by airline in display
order. The first selectable row is the reference; a later selectable row of
the same airline with a unique flight number and a different `BigDecimal`
fare is the target. An invalid first row disqualifies the airline. If no
airline qualifies, the test fails as "test data unavailable" with a
per-airline summary. The reused capture checks five POST fields: `fromPort`,
`toPort`, `airline`, `flight` and `price`. Owner-reported initial regression
at 12:07:39 PT: 18/18 passed, Surefire 38.75 s, Maven 41.246 s.

### Controlled failure experiment (12:28:56 PT)

On Boston to London (Virgin America), the test temporarily selected reference
flight 43 (row 1, $472.56) instead of target flight 12 (row 4, $765.32). The
four predicted soft failures (flight mismatch, flight equals reference, price
mismatch, price equals reference fare) were aggregated into one failed test.
XML checked before restoration: 17 passed, 1 failed, 0 errors, 0 skipped;
Surefire 34.73 s; AV-012 1360 ms; setUp 353 ms and tearDown 92 ms passed.
Maven 37.398 s is owner-reported. The original line was restored afterwards.
No new application defect was identified.

### Recovery regression (independently verified current XML)

Owner-reported: 18/18 passed, Surefire 54.57 s, Maven 56.942 s. Verified in
`testng-results.xml` and `TEST-TestSuite.xml` (15:01:54–15:02:48 PT):
18 passed, 0 failures, 0 errors, 0 skipped, Surefire 54.572 s.

| Test | Invocation | setUp | Test | tearDown | Result |
|---|---|---:|---:|---:|---|
| AV-011 | flight 43 | 340 ms | 2315 ms | 94 ms | PASS |
| AV-011 | flight 9696 | 366 ms | 1851 ms | 86 ms | PASS |
| AV-012 | single run | 338 ms | 1775 ms | 83 ms | PASS |

Suite times varied between runs (34.73–54.57 s); the cause was not
investigated. Only one route and one airline pair were exercised.

## Checkpoint 021 — December 21, 2026 (Pacific Time)

**AV-013 — Fare Stability During Passenger Name Modification**

**Status:** AV-013 passed; its controlled financial failure behaved as
predicted. Commits: parent `cd1153f`, implementation `95a163a`. BD-001
remains open and unchanged.

### Implementation

`PurchasePage.isFieldFocused()` compares a passenger field, located with the
existing locators, against the browser's active element, with no assertions.
`FareStabilityTest` selects the first selectable Boston-to-London flight with
a unique number and checks that the purchase form is ready. A private,
immutable `FareSnapshot` (base fare, fees and taxes, total cost) captures the
baseline once, before any passenger data changes; it is never replaced.
Three stages use `replacePassengerField`: enter "Jon Smith", replace with
"John Smith", then clear with an empty string. Each stage hard-asserts the
exact field value and the loss of focus, then re-reads all three amounts.
The nine financial comparisons use `BigDecimal.compareTo()` in a SoftAssert,
never record `equals()`. Amounts follow the AV-003 parsing rules. The test
compares only against its own baseline, so it is independent of BD-001.

### Execution evidence

Owner-reported initial regression at 18:09:07 PT: 19/19 passed, Surefire
63.80 s, Maven 01:06 min, AV-013 4848 ms.

Controlled failure: a temporary, test-local stage-2 injection added 50.00 to
the base fare and the total cost. The arithmetic stayed consistent; this was
not an application defect. XML checked before restoration (18:28:31–18:29:25
PT; owner-reported 18:29:26): 18 passed, 1 expected failure, 0 errors,
0 skipped, Surefire 54.918 s, AV-013 5319 ms. There were exactly two
failures: Price expected 400, found 450.00; Total Cost expected 914.76, found
964.76. The injection was then removed.

Recovery regression, independently verified in the current
`testng-results.xml` and `TEST-TestSuite.xml` (18:39:57–18:40:49 PT): 19
passed, 0 failures, 0 errors, 0 skipped, Surefire 51.743 s. Maven total
54.081 s is owner-reported.

| Test | Invocation | setUp | Test | tearDown | Result |
|---|---|---:|---:|---:|---|
| AV-013 | single run | 420 ms | 2626 ms | 91 ms | PASS |

### Limitations

Amounts are read once after each blur. A delayed asynchronous recalculation
would not be detected, and the test does not wait for amounts to change.
If the amounts are fixed when the page loads, the test passes trivially.
Clearing with `clear()` and an empty string may fire different events than
manual deletion. Focus checks confirm only that focus left the name field.

## Checkpoint 022 — December 22, 2026 (Pacific Time)

**AV-014 — Combinatorial Passenger Name Input Integrity**

**Status:** AV-014 passed all nine name combinations; its controlled failure
behaved as predicted. Commits: parent `a62e96d`, implementation `7bb432f`.
BD-001 remains open and unchanged.

### DOM investigation

Owner-provided browser inspection (not independently verified): the five
passenger fields are text inputs with no declared `maxlength`, `minlength`,
`required` or `pattern` constraints. Nothing is assumed about server-side
validation.

### Implementation

`PassengerNameIntegrityTest.java` uses a non-parallel DataProvider to build
the full 3x3 Cartesian product of first names (Anne, Anne Marie, Anne-Marie)
and last names (Smith, Smith Jones, Smith-Jones), first names outermost,
joined by one ASCII space. The provider rejects anything other than nine
unique combinations; case IDs run 01–09. Each invocation uses a fresh browser
session from `BaseTest`, selects a uniquely numbered Boston-to-London flight,
checks that the purchase form is ready and the name field is visible, enabled
and editable, enters the name with `replacePassengerField` and checks that the
field lost focus. The value from `getFieldValue(NAME)` must exactly equal the
expected name, with no trimming, normalization or case conversion. Failure
messages show null-safe values and lengths. Page Objects were reused unchanged.

### Execution evidence

Owner-reported initial regression at 10:51:45 PT: 28/28 passed, Surefire
57.51 s, Maven 01:07 min.

Controlled failure (historical XML, checked before restoration; suite
11:50:20–11:51:14 PT): a temporary, test-local block replaced hyphens with
ASCII spaces after the actual value was read. As predicted, cases 03, 06, 07,
08 and 09 failed with `AssertionError`, and 01, 02, 04 and 05 passed. Six
characters were replaced across five cases, and expected and actual lengths
stayed equal (16 or 22). 28 total, 23 passed, 5 failed, 0 errors, 0 skipped;
Surefire 54.888 s; Maven 57.357 s is owner-reported. The block was removed;
no application defect was identified.

Recovery regression, independently verified in the current
`testng-results.xml` and `TEST-TestSuite.xml` (suite 12:04:21–12:05:19 PT;
owner-reported Maven finish 12:05:20, total 01:02 min): 28 passed,
0 failures, 0 errors, 0 skipped, Surefire 59.247 s. Cases 01–09 each appear
once with the approved names. All nine setUp (359–415 ms) and tearDown
(89–120 ms) methods passed. Calculated from TestNG method durations: combined
AV-014 test time 16.426 s, average 1825.1 ms, minimum 1558 ms (case 07),
maximum 2287 ms (case 08).

### Coverage limitations

Only browser-side preservation of the field value is verified. The form is
not submitted, so server-side persistence and validation are not covered.
There is no leading/trailing whitespace coverage, and no business length
boundary has been confirmed.

## Checkpoint 023 — December 22, 2026 (Pacific Time)

**AV-015 — International Passenger Name Integrity and Unicode Transformation Verification**

**Status:** AV-015 passed all six Unicode cases; its controlled transformation
experiment behaved as predicted. Commits: parent `da4033c`, implementation
`447598c`. BD-001 remains open and unchanged.

### Implementation

`InternationalPassengerNameTest.java` (100 lines) reuses the AV-014 browser
workflow with a non-parallel DataProvider of six independent cases written
as `\uXXXX` escapes: precomposed (INT-01) and decomposed (INT-02) accented
characters, ASCII (INT-03) and typographic (INT-04) apostrophes, Ukrainian
Cyrillic (INT-05) and Chinese (INT-06). The provider rejects anything other
than six unique IDs and names. Exact `Objects.equals` is the only pass/fail
criterion, with no normalization. Failure messages show null-safe UTF-16
lengths, code point counts and full `U+%04X` sequences; NFC equivalence
(`java.text.Normalizer`) is reported for information only.

### Execution evidence

Initial regression (historical XML, suite finished 16:05:19 PT): 34/34
passed, Surefire 127.167 s; Maven 02:09 min is owner-reported.

Controlled Unicode experiment (historical XML, suite finished 16:27:38 PT):
temporary, test-local transformations ran after pre-injection checks
confirmed the original browser value. INT-01 simulated diacritic loss (length
11 to 11, NFC-equivalent false). INT-02 simulated canonical normalization
(length 12 to 11, U+0065 U+0301 to U+00E9, NFC-equivalent true). Both failed
only at the original Name mismatch assertion; both pre-injection checks
passed. 34 total, 32 passed, 2 expected failures, 0 errors, 0 skipped;
Surefire 108.979 s; Maven 01:51 min is owner-reported. The block was removed;
no application defect was established.

Recovery regression, independently verified in the current
`testng-results.xml` and `TEST-TestSuite.xml` (suite 16:39:46–16:41:43 PT;
owner-reported Maven finish 16:41:44, total 01:59 min): 34 passed,
0 failures, 0 errors, 0 skipped, Surefire 117.407 s. All six AV-015 and nine
AV-014 cases passed, each once; INT-01 and INT-02 parameters remain distinct.
All AV-015 setUp and tearDown methods passed. Calculated from TestNG
durations: AV-015 tests 20.601 s (average 3433.5 ms), setUp 2.045 s,
tearDown 0.559 s, full lifecycle 23.205 s.

### Engineering observations

The XML reports keep the original Unicode characters with no replacement
characters, while the owner-reported Maven console showed garbled output;
the encoding root cause is unconfirmed. Execution times varied across runs
(INT-03: 7939, 6511 and 2526 ms; WebForm submission 16.576 s in the recovery
run); no performance root cause has been established.

### Coverage limitations

Only browser-side input preservation is verified; server persistence and
rendering are not. Whether Unicode normalization is acceptable depends on
actual business requirements. In a production environment, exploratory
coverage depth should be prioritized by business risk and available resources.

## Checkpoint 024 — December 23, 2026 (Pacific Time)

**AV-016 — Card Type Selection and Data Integrity Verification**

**Status:** AV-016 passed; its controlled failure behaved as predicted.
Commits: parent `b54ab43`, implementation `850ce07` ("Add AV-016 card type
selection and data integrity verification"). Owner-reported Git statistics:
2 files changed, 148 insertions, 0 deletions (`PurchasePage.java` +39, new
`CardTypeSelectionTest.java` +109). BD-001 remains open and unchanged.

### Implementation

`PurchasePage` locates `#cardType` within the purchase form and uses Selenium
`Select`, exposing an immutable `CardTypeOption` record (label, value,
enabled, selected) but no `WebElement` or `Select` objects. The test keeps
independent expectations in `Map.of` (Visa → `visa`, American Express →
`amex`, Diner's Club → `dinersclub`) and hard-asserts the preconditions:
visible, enabled, single-select, exactly three options, unique labels and
values, each expected label/value pair exactly once, all options enabled,
in any order. Four stages follow: initial Visa (no action), American Express,
Diner's Club and Visa again. After each stage, the test re-reads the
selection state, requires exactly one selected option with the expected
label, and compares the select's DOM value with the mapping. `BaseTest` and
the existing Page Objects were reused; there are no dependency or
configuration changes.

### Execution history

| Run (PT) | Result | Surefire | Maven | Notes |
|---|---|---:|---:|---|
| Dec 22, 18:46:52 | 34 passed, 1 failed | 158.033 s | 02:40 | AV-016 passed (9.249 s); AV-015 INT-02 timed out |
| Dec 22, 19:02:10 | 35/35 passed | 159.121 s | 02:40 | No source changes; AV-016 3.851 s; INT-02 3.241 s |
| Dec 23, 15:57:50 | 34 passed, 1 expected failure | 99.960 s | 01:51 | Controlled AV-016 failure |
| Dec 23, 16:11:30 | 35/35 passed | 118.078 s | 02:00 | Final recovery |

All four runs had zero errors and zero skips. Maven times are
owner-reported. The first three rows were verified in XML before those
reports were replaced. In the first run, INT-02 raised a `TimeoutException`
while waiting for `table.table` in `FlightResultsPage.getDisplayedFlights`,
before passenger name entry; the root cause is unconfirmed.

### Controlled failure experiment

A temporary block in `verifyStage()` ran at Stage 2 only, after the
selected-count and label checks passed with American Express selected. A
pre-injection check confirmed the real DOM value `amex`, and the local value
was then substituted with `visa`. The original DOM value assertion (line 113
of the temporary version) failed with an `AssertionError`: expected `amex`,
actual `visa`, selected label American Express. Stage 1 passed; Stages 3 and
4 were not reached because of the hard assertion. All other 34 invocations
passed, and the block was then removed. This demonstrated assertion
sensitivity; it did not establish an application defect.

### Final recovery evidence (current XML)

Verified in the current `testng-results.xml` and `TEST-TestSuite.xml` (suite
16:09:32–16:11:30 PT): 35 passed, 0 failures, 0 errors, 0 skipped; TestNG
117.729 s, Surefire 118.078 s. AV-016 setUp took 399 ms, the test 3384 ms and
tearDown 91 ms (full lifecycle 3874 ms, calculated). AV-014 (9/9), AV-015
(6/6), AV-011 (43, 9696) and AV-012 passed, and every browser lifecycle
method passed. AV-009 (`FlightSelectionIntegrityCheck`) is absent from the
regular regression.

### Observations and limitations

INT-02 has passed three consecutive runs since its timeout; the cause remains
unknown. No timeout changes or automatic retries were introduced. The CDP
159/158 compatibility warning remains unresolved. The card mappings are the
observed laboratory baseline. AV-016 verifies browser-side selection
integrity only; payment processing, request submission and server-side
behavior are not covered. The Card Type accessible label association is
reserved for a separate investigation; no new defect is registered here.

## Checkpoint 025 — December 23, 2026 (Pacific Time)

**AV-017 — Card Type Accessibility and BD-002 Defect Investigation**

**Status:** AV-017 confirmed two accessibility findings; BD-002 registered
and open. The regular regression passed 35/35. Owner-reported commits:
parent `7d661f0`; implementation `06c931f` ("Add AV-017 card type accessible
name and label association diagnostic check"; `PurchasePage.java` +54, new
`CardTypeAccessibilityCheck.java` +77); defect documentation `0afc51c`
("Document BD-002 card type accessible name and label association defect";
new BD-002 document, +134). Combined: 3 files, 265 insertions, 0 deletions.

### Accessibility investigation

AV-016 verifies functional card selection: options, selected label and DOM
value. AV-017 verifies how the control is exposed to assistive technology.
On the purchase page, the visible caption is "Card Type" and its label has
`for="creditCardType"`, while the dropdown's `id` is `cardType`. The computed
accessible name is an empty string, and the native `label.control` is not
the dropdown.

### Implementation and code review

`PurchasePage.getCardTypeLabelDiagnostics()` returns an immutable
`CardTypeLabelDiagnostics` record and exposes no `WebElement`. The label is
identified independently of `for` and `label.control`: visible form labels
are matched by a normalized caption built by a read-only DOM traversal.
The accessible name comes from Selenium `getAccessibleName()`; the
association is checked with `label.control === select`. Structural
preconditions are hard assertions; the accessible name and the association
are two independent SoftAssert checks followed by `assertAll()`. The `*Check`
class name keeps AV-017 out of the default Surefire run. There are no Maven
configuration or dependency changes.

Independent review improvements before the first run: support for nested
caption text and wrapped controls; exclusion of dropdown option content;
verification of the actual `select` element type; verification of
uniqueness and purchase-form membership; and `findElements`-based checks
that avoid premature lookup failures. Remaining limitation: caption
extraction includes text in hidden descendants of the label.

### Diagnostic execution — AV-017

Run on December 23 at 17:39:42 PT using `test -Dtest=CardTypeAccessibilityCheck`:
1 invocation, 1 failure, 0 errors, 0 skipped. All structural preconditions
passed. One `AssertionError` from `assertAll()` (line 68) contained both
findings: accessible name expected `Card Type`, found empty; `label.control`
expected `true`, found `false`. This is a genuine application defect
finding, and the check keeps its failed status.

Historical TestNG evidence (verified before `testng-results.xml` was replaced
by the regression): setUp 2.037 s, test 2.711 s, tearDown 0.222 s (lifecycle
4.970 s, calculated), suite 5.006 s. Retained class-level reports: Surefire
`<testcase>` 2.713 s and `<testsuite>` 5.277 s; TestNG JUnit-style class
4.970 s. Maven total 7.718 s is owner-reported.

### BD-002 registration

[BD-002](docs/defects/BD-002-card-type-label-association.md): Open, proposed
severity Major, proposed priority P2. Relevant criteria: WCAG 2.2 SC 1.3.1,
2.5.3 and 4.1.2, plus HTML Technique H44. This is not a complete WCAG audit.
Actual screen reader and label-click behavior were not tested, and no
application-side correction has been implemented. BD-001 remains open and
unchanged.

### Final regular regression

Verified in the current `testng-results.xml` and `TEST-TestSuite.xml` (suite
18:19:46–18:22:11 PT; owner-reported Maven finish 18:22:12, total 02:26 min):
35 passed, 0 failures, 0 errors, 0 skipped; TestNG 144.773 s, Surefire
145.181 s. All 34 browser setUp/tearDown pairs passed; `EnvironmentSmokeTest`
requires no browser. AV-016 passed in 5.459 s (lifecycle 5.909 s,
calculated). AV-014 (9/9), AV-015 (6/6), AV-011 and AV-012 passed. AV-009 and
AV-017 are absent from the regular execution.

### Engineering observations

INT-02 passed in 11.256 s, its fourth consecutive success since the earlier
timeout. Overall test duration does not show time spent waiting for a
particular element. The original timeout's root cause remains unknown, and
no timeout or retry changes were introduced.

## Checkpoint 026 — December 24, 2026 (Pacific Time)

**API-001 — REST Assured Integration and Booking API Response and Data
Integrity Verification**

**Status:** API-001 passed in a dedicated execution; the regular regression
passed 35/35 without it. No application defect was established.

### Implementation and Git history

Owner-reported commits: parent `bee06f7`; implementation `bf5df37` ("Add
REST Assured integration and API-001 booking creation and data integrity
verification"). Owner-reported Git statistics: 2 files changed, 483
insertions, 0 deletions (`pom.xml` +15, new `BookingIntegrityIT.java` +468).
The commit exists locally; GitHub publication has not been confirmed.

### Architecture and dependency integration

API-001 is the project's first dedicated REST API test. `pom.xml` adds REST
Assured 7.0.1 and `json-path-gpath` 7.0.1, both in test scope and sharing a
`rest-assured.version` property, alongside Java 21, TestNG 7.11.0 and Maven
Surefire 3.5.4. Owner-reported: the dependency tree was checked and showed
no version conflicts. The test lives in the new `com.eloria.api` package and
runs independently of `BaseTest`: `BookingIntegrityIT` initializes no
Selenium or WebDriver session. The `*IT` class name falls outside Surefire's
default include patterns, so API-001 runs only through an explicit filter
(`-Dtest=BookingIntegrityIT`). No Failsafe plugin was added, and the Surefire
configuration is unchanged.

### API-001 test design

The target is the Restful Booker public practice API
(`https://restful-booker.herokuapp.com`). The test makes two requests:

| Stage | Request | Verification |
|---|---|---|
| 1–2 | `POST /booking` with a synthetic fixture | HTTP 200, JSON media type, JSON object root, positive integer `bookingid`, `booking` object, seven fields |
| 3–4 | `GET /booking/{id}` with the returned ID | HTTP 200, JSON media type, JSON object root, the same seven fields at root level |

The seven fields are `firstname`, `lastname`, `totalprice`, `depositpaid`,
`bookingdates.checkin`, `bookingdates.checkout` and `additionalneeds`.
Expected values are separate constants that duplicate the fixture and never
come from either response. Each field check requires the exact JSON type,
distinguishes a missing field from an explicit `null`, and requires
`YYYY-MM-DD` dates. Non-integer numbers are parsed as `BigDecimal`
(`NumberReturnType.BIG_DECIMAL`), and `totalprice` is compared with
`compareTo`, without floating-point conversion.

Status, media type, body, root and ID checks are hard assertions because
later stages depend on them. The field checks are SoftAssert checks
followed by one `assertAll()`. A request-specific `RestAssuredConfig`
(with no global REST Assured state) disables automatic redirects for both
requests, and both requests ask for JSON responses
(`Accept: application/json`). The POST request also sends an explicit
`Content-Type: application/json` without an appended charset. The
diagnostics are designed not to log complete response bodies or raw
parser messages. A malformed media type is replaced by a placeholder, and
unexpected media-type parameters are identified by position only.
Individual synthetic field values can appear in assertion messages. An
unexpected third-party exception kept as a failure's cause can still carry
its original message.

### Independent code review

Corrections made before the first execution:

- **Preserved field failures:** a later hard failure no longer discards soft
  failures already recorded. Both are reported in one `AssertionError` that
  keeps the original failure as its cause.
- **Network exceptions:** checked and unchecked exceptions (for example,
  `ConnectException`) are reported with the stage where they occurred.
- **Redirects:** automatic redirects are disabled, so a 3xx response fails
  the status check instead of being followed silently.
- **NumberReturnType:** migrated to the common
  `io.restassured.common.config.NumberReturnType`.
- **JSON parsing diagnostics:** parse failures report only the chain of
  exception class names. The direct Groovy exception dependency was removed
  in favor of catching `RuntimeException`.
- **Restricted diagnostics:** a received media type is shown only when it is
  a bare, bounded `type/subtype` token. An unexpected root is reported by
  JSON type only.

Only the success path and the monetary mismatch path (see the controlled
experiment below) were exercised by execution. Network failures, redirects,
non-JSON responses, malformed bodies and the combined hard-plus-soft
failure report were verified by code review only.

### Execution history

| Run (PT, Dec 24) | Scope | Result | TestNG | Surefire | Maven |
|---|---|---|---:|---:|---:|
| 09:52:12 | Post-dependency regression | 35/35 passed | 66.116 s | 66.48 s | 01:08 min |
| 12:01:05–12:01:06 | First API-001 execution | 1/1 passed | method 913 ms; suite 934 ms | testcase 0.914 s; class 1.177 s | 2.826 s |
| 12:12:08–12:13:15 | Regression isolation | 35/35 passed | 66.804 s | 67.144 s | 01:08 min |
| 12:29:51 | Controlled financial failure | 1 intentional failure | method 153 ms; suite 178 ms | testcase 0.156 s; class 0.454 s | — |
| 12:38:59–12:39:00 | API recovery | 1/1 passed | method 977 ms; suite 1.002 s | testcase 0.977 s; class 1.279 s | 4.795 s |
| 12:58:58–13:00:08 | Final regular regression | 35/35 passed | 69.283 s | 69.623 s | approx. 01:11 min |

All runs had zero errors and zero skips. The TestNG and Surefire values in
the first four rows are historical XML evidence, verified before those
reports were replaced. For the API recovery run, the retained
`BookingIntegrityIT` class-level reports still support the testcase
duration (0.977 s), the class duration (1.279 s) and the fork ID
(`2026-12-24T12-38-58_756-jvmRun1`). Its TestNG method (977 ms) and suite
(1.002 s) durations are historical only. The final row is verified in the
current `testng-results.xml` and `TEST-TestSuite.xml`. Maven totals come
from console output and owner-provided execution summaries: 2.826 s (first
API-001 execution) and 4.795 s (API recovery) were reported from earlier
Maven console output. The two 01:08 min totals come from owner-provided
summaries. The final run's 01:11 min was observed in the current console
output.

### Controlled failure experiment

A temporary local method, `verifyOneCentPriceMismatchControl()`, first
validated the original fixture successfully. It then copied it and changed
only `totalprice` from 475 to 475.01 (a difference of 0.01). The simulated
value was parsed as `BigDecimal`, and the original monetary validator
detected the mismatch. `SoftAssert.assertAll()` raised an `AssertionError`
(line 170 of the temporary version) whose message contained only the
expected `totalprice` mismatch. The control method made no HTTP requests.
TestNG reported one ignored method, because the filter excluded the original
API method. The temporary method was then removed completely, and the
original implementation was restored, recompiled and passed the recovery
run. This demonstrated assertion sensitivity; it did not establish an
application defect.

### Regression isolation and report investigation

Confirmed regular baseline (current XML): 18 classes, 35 invocations
(AV-005 ×3, AV-011 ×2, AV-014 ×9, AV-015 ×6, `WebFormTest` ×2 and 13 classes
×1). All 34 browser setUp/tearDown pairs passed; `EnvironmentSmokeTest`
requires no browser. AV-009 (`FlightSelectionIntegrityCheck`), AV-017
(`CardTypeAccessibilityCheck`) and API-001 (`BookingIntegrityIT`) were
excluded. In the final run, AV-015 INT-02 took 2.064 s and AV-016 2.406 s.

An initial assessment incorrectly concluded that `BookingIntegrityIT` took
part in the final regression. That conclusion rested on a search that
matched leftover class-level reports from the API recovery run (fork
`2026-12-24T12-38-58_756-jvmRun1`, timestamp 12:39:00), not the final
regression (fork `2026-12-24T12-58-58_308-jvmRun1`). The current suite XML
contains no `BookingIntegrityIT` class, test-method or testcase entries; the
class appears only as a classpath entry. Both `testng-failed.xml` copies
still list `verifyOneCentPriceMismatchControl` from the controlled failure,
although the latest run had no failures.

Lesson: `target/surefire-reports` accumulates class-level reports and
`testng-failed.xml` across runs, and Surefire does not delete them between
filtered and unfiltered executions. Execution claims must rest on actual
execution entries in the current suite reports, matched by fork identifier
and suite timestamps. CI/CD runs should start from a clean report
directory (for example, `mvn clean test`) and archive reports per run.

### Observations and limitations

Restful Booker is a shared public environment, so its data and availability
are outside the project's control. Synthetic bookings were not cleaned up,
and booking IDs were not recorded. Individual HTTP response times were not
measured. The test verifies the data at retrieval time only; long-term
persistence is not established. The SLF4J provider warning and the Chrome
CDP 159/158 compatibility warning remain. Maven is available through the
version bundled with IntelliJ IDEA but is not on the system `PATH`. BD-001
and BD-002 remain open and unchanged, and no new application defect was
registered.

## Checkpoint 027 — December 24, 2026 (Pacific Time)

**API-002 — Booking Isolation, Shared API Architecture and Controlled
Financial Integrity Experiments**

**Status:** API-001 was refactored onto a shared support layer, and API-002
was added. Both pass separately and together. Two controlled experiments
confirmed that the financial validation detects a one-cent difference and
swapped booking records. The regular regression passed 35/35 without the API
tests. No application defect was established.

### Implementation and Git history

Owner-verified commit sequence: `26ace95` → `2a965ef` → `3dca496`
(`26ace95` is the parent of `2a965ef`, which is the parent of `3dca496`).

| Commit | Message | Changes |
|---|---|---|
| `2a965ef` | Extract reusable BookingFixture and BookingApiSupport from API-001 | 3 files, 454 insertions, 409 deletions: new `BookingFixture.java` (19 lines), new `BookingApiSupport.java` (414 lines), `BookingIntegrityIT.java` reduced from 468 to 80 lines |
| `3dca496` | Add API-002 booking isolation and data integrity verification | new `BookingIsolationIT.java` (203 lines) |

Combined: 4 files changed, 657 insertions, 409 deletions (net growth of 248
lines). Owner-verified: the working tree was clean after both commits, and
local `main` was ahead of `origin/main` by 2. GitHub publication has not been
confirmed.

### Shared API architecture

`BookingFixture` is a package-private record. It holds the literal JSON
request body and, defined separately, the seven expected field values.
`BookingApiSupport` is a stateless, package-private `final` class with a
private constructor and only static methods. It provides:

- the POST and GET requests (request-specific `RestAssuredConfig`, no
  redirects);
- the hard structural checks (status, media type, body, JSON object root,
  positive `bookingid`, nested object);
- the soft field-level checks, with exact `BigDecimal` monetary comparison;
- failure aggregation (`withRecordedFieldFailures`).

Each test invocation creates its own `SoftAssert` and passes it in, so no
assertion state is shared between tests. API-001 keeps its original business
scenario, fixture, independent expectations, stage labels and validation
behaviour. No dependencies, Maven configuration or global REST Assured
configuration were changed.

### API-002 test design

Business risk: creating a second booking could overwrite the first, or
retrieval by ID could return another booking's data. API-001 can detect an
incorrect retrieval when the returned data differs from its expected
fixture. However, it does not create a second booking and therefore cannot
deliberately exercise the risk of a second creation overwriting the first.
API-002 explicitly creates that condition and verifies the integrity of both
records.

There are two synthetic bookings, each with its own literal request body and
an independent `BookingFixture`. Booking A has `totalprice` 475 and Booking B
has `totalprice` 575. Both use Lia Eloria, `depositpaid` true,
2027-03-10 through 2027-03-15, and `additionalneeds` `Breakfast-<UUID>`.

One UUID is generated locally per invocation (`UUID.randomUUID()`), before
any request, and is shared by both bookings. All six non-price fields are
therefore identical. The UUID separates this run's bookings from older
bookings in the shared environment: a retrieval that returns a booking from
another run fails on `additionalneeds`. `totalprice` is the only field that
distinguishes A from B.

Hard preconditions run before any request:

- the prices are exactly 475 and 575;
- the non-price expectations are identical;
- the marker occurs exactly once in each request body;
- the request bodies differ only in `totalprice`.

| Stage | Operation | Verification |
|---|---|---|
| 1–2 | `POST /booking` (Booking A) | structure, positive ID-A, nested `booking` vs Fixture A |
| 3–4 | `POST /booking` (Booking B) | structure, positive ID-B, nested `booking` vs Fixture B |
| 5 | Identity check | both IDs positive and distinct; a collision reports both IDs |
| 6–7 | `GET /booking/{ID-B}` | root object vs Fixture B |
| 8–9 | `GET /booking/{ID-A}` | root object vs Fixture A |

There are four response validations, each covering seven expected fields.
The retrieval order is intentionally reversed, so Booking A is verified
last, after every other write and read. Expected values never come from a
server response. Only booking IDs are taken from responses, for addressing
the GET requests and for the identity check.

Field checks are soft; structural and identity checks are hard. Earlier
field failures are kept if a later hard failure interrupts the run.
Messages identify API-002, the booking, the stage and the booking ID when
known, and they do not log complete bodies. The success path makes exactly
two POST and two GET requests. There is no authentication, no DELETE, PUT
or PATCH, and no retry.

### Controlled experiment 1 — API-001 financial sensitivity after refactoring

A temporary method built three in-memory responses with REST Assured
`ResponseBuilder` (HTTP 200, `application/json`). Their bodies differed from
`REQUEST_BODY` only in `totalprice`. The method passed them through the
shared `requireJsonObjectResponse()` and `verifyBookingFields()` with the
unchanged API-001 fixture.

475 and 475.00 passed. 475.01 produced exactly one intended financial
mismatch (`field 'totalprice' expected 475 (number) but found 475.01
(number)`), raised by `assertAll()` at line 164 of the temporary
`BookingIntegrityIT.java`. The shared validator detected the difference
using `BigDecimal.compareTo()`. No live booking requests were made.

The temporary method was removed. The restored 80-line source matched the
pre-experiment source in the independent comparison.

### Controlled experiment 2 — API-002 swapped booking responses

The four HTTP call sites were temporarily replaced with in-memory
`ResponseBuilder` responses, using synthetic IDs 101 (Booking A) and 202
(Booking B). Both POST responses were correct. A simulated record store was
resolved through the IDs extracted by the unchanged POST validation, and it
deliberately returned Booking B data for ID 101 and Booking A data for
ID 202. Fixtures, expected values, stage labels and validation logic were
unchanged.

Stages 1–5 passed. The two GET validations each recorded one mismatch:

- Stage 7, Booking B (`GET /booking/202`): expected 575, found 475.
- Stage 9, Booking A (`GET /booking/101`): expected 475, found 575.

Exactly two financial soft failures were collected in one `AssertionError`,
raised by the original final `assertAll()` (line 157 of the temporary
`BookingIsolationIT.java`). The run had one failed invocation and zero
errors. No live booking requests were made.

All six temporary blocks were then removed. The restored source was 203
lines, and its full Git blob (`0cb0465da0a5b966750ac0b0d95e1342ea6ee822`)
was independently verified before committing.

### Engineering observation — aggregate amounts can hide record-level errors

Derived from experiment 2: the expected aggregate is 475 + 575 = 1050, and
the swapped aggregate is 575 + 475 = 1050. An aggregate-only financial
assertion would have passed even though both individual booking amounts
were wrong. Record-level validation against independent expectations
detected both mismatches.

In booking and payment systems, charges, refunds and invoices are attached
to individual records. A correct total therefore does not show that each
customer's record carries the correct amount. Financial integrity checks
should compare amounts per record and identifier, not only totals. This is
an observation about test design; no such defect was found in the
application.

### Execution history

| # | Run (PT, Dec 24) | Scope | Result | TestNG | Surefire | Maven |
|---|---|---|---|---:|---:|---:|
| 1 | 17:03:47–17:03:48 | API-001 post-refactoring | 1/1 passed | method 1041 ms; suite 1065 ms | class 1.300 s | 4.576 s |
| 2 | 17:19:31 | API-001 controlled financial failure | 1 intentional failure | method 176 ms; suite 203 ms | class 0.430 s | 3.032 s |
| 3 | 17:29:50–17:29:51 | API-001 recovery | 1/1 passed | method 880 ms; suite 905 ms | class 1.113 s | 4.028 s |
| 4 | 17:33:47–17:35:46 | Post-refactoring regular regression | 35/35 passed | suite 119.698 s | 120.173 s | 02:02 min |
| 5 | 18:26:33–18:26:34 | First standalone API-002 execution | 1/1 passed | method 1322 ms; suite 1349 ms | class 1.629 s | 5.629 s |
| 6 | 18:52:13 | API-002 controlled swap | 1 intentional failure (2 soft failures) | method 281 ms; suite 319 ms | class 0.650 s | 4.078 s |
| 7 | 19:02:00–19:02:01 | API-002 recovery | 1/1 passed | method 1087 ms; suite 1114 ms | class 1.334 s | 4.440 s |
| 8 | 19:07:26–19:07:29 | Combined API regression | 2/2 passed | API-001 2102 ms; API-002 428 ms; suite 2.572 s | 2.930 s | 5.101 s |
| 9 | 19:12:40–19:13:49 | Final regular regression | 35/35 passed | suite 68.738 s | 69.242 s | 01:10 min |

All nine runs had zero errors and zero skipped tests. Run 2 additionally
reported one ignored method, because the explicit method filter excluded the
live API-001 method. In run 8, both tests ran sequentially (API-001 first)
in one reported JVM fork (`2026-12-24T19-07-25_698-jvmRun1`). No
interference was observed in this execution order. Maven totals come from
console output.

### Report evidence and freshness

- **Current XML:** `testng-results.xml` and `TEST-TestSuite.xml` belong to
  run 9 (fork `2026-12-24T19-12-39_851-jvmRun1`, suite 19:12:40–19:13:49).
- **Retained class-level reports:**
  - `TEST-com.eloria.api.BookingIntegrityIT.xml` is from run 3 (fork
    `2026-12-24T17-29-50_370-jvmRun1`).
  - `TEST-com.eloria.api.BookingIsolationIT.xml` is from run 7 (fork
    `2026-12-24T19-01-59_955-jvmRun1`).
  - The `junitreports` files for both API classes are from run 8 (2.102 s
    and 0.428 s).
- **Historical XML, verified during this session and since replaced:**
  - runs 1, 2, 4, 5 and 6;
  - the original `testng-results.xml` files from runs 3, 7 and 8;
  - run 8's `TEST-TestSuite.xml`, which was overwritten by run 9 and is no
    longer available.
- **Console only:** all Maven totals.

Both `testng-failed.xml` copies are still from the 18:52 controlled swap and
list `BookingIsolationIT.verifyBookingIsolationAndDataIntegrity`. The
experiment reused the live method name, so rerunning those historical
failure suites after restoration would execute the current live
implementation and send real requests; it would not repeat the experiment.
Future CI/CD consideration: keep reports separately for each execution, by
starting from a clean report directory and archiving reports per run.

### Final regular regression and limitations

Run 9 had 18 regular classes and 35 successful invocations, with unchanged
per-class counts. All 34 browser setUp/tearDown pairs passed. API-001,
API-002, AV-009 and AV-017 were excluded. AV-011, AV-012, AV-014 (9/9),
AV-015 (6/6) and AV-016 passed, and INT-02 passed in 1574 ms. The existing
CDP 159/158 and SLF4J warnings remain. No dependency or timeout changes were
made.

Restful Booker is a shared public environment. Synthetic bookings are not
deleted, and booking IDs were not recorded. Authentication and payment
processing were not tested, and no claims are made about concurrency or
long-term persistence. No new application defect was registered. BD-001 and
BD-002 remain open and unchanged.

## Checkpoint 028 — December 25, 2026 (Pacific Time)

**API-003 — Authenticated Partial Booking Update and Data Integrity
Verification**

**Status:** API-003 passed live, in its recovery run and in a combined run
with API-001 and API-002. A controlled experiment confirmed that it detects
an acknowledged but unpersisted update. The regular regression passed 35/35
without the API tests. No application defect was established.

### Business risk and objective

A partial update can return a successful response even though the changed
value was never persisted. It can also unintentionally modify booking fields
it was not meant to touch. API-001 and API-002 cover creation, retrieval and
isolation between bookings, but neither changes an existing booking.

API-003 changes exactly one field, `depositpaid`, from true to false. It
verifies the PATCH response and, separately, a later GET of the same booking,
both against an independently defined updated state. All six other fields
must keep their values and JSON types throughout.

### Implementation and Git history

Owner-verified commit sequence: `432fc76` → `a479206` (`432fc76` is the
parent of `a479206`).

| Commit | Message | Changes |
|---|---|---|
| `a479206` | Add API-003 authenticated partial booking update and data integrity verification | `BookingApiSupport.java` 163 insertions, 1 deletion; new `BookingPartialUpdateIT.java` (236 lines) |

Total: 2 files changed, 399 insertions, 1 deletion. Owner-verified: both
committed Git blob hashes match the reviewed source versions. The one deleted
line is a corrected comment on the shared request configuration; no existing
method changed. `BookingFixture.java`, API-001, API-002, `pom.xml` and the
Surefire configuration are unchanged. GitHub publication has not been
confirmed.

### Test architecture

Additions to `BookingApiSupport`:

- `requestAuthToken(username, password)`: `POST /auth` with credentials
  serialized by `groovy.json.JsonOutput`, which comes in transitively, so no
  dependency was added;
- `requireAuthToken(context, response)`: requires a JSON object without a
  `reason` field and a nonblank string `token` made only of RFC 6265
  cookie-octets (no length limit or other format rule is imposed);
- `patchBooking(bookingId, token, patchBody)`: sends the token as the
  `token` cookie of that request only;
- `requireRedactedJsonObjectResponse(context, response)`: a structural check
  for the authentication and PATCH responses;
- the private helpers `isSafeCookieValue`, `isCookieOctet` and
  `redactedAssertion`, and the private `RedactedRequestFailure` class.

All requests reuse the existing request-specific `RestAssuredConfig`, which
disables redirects. The tests do not modify REST Assured global settings,
and they use no shared request specification, no filters and no logging.

`BookingPartialUpdateIT`:

- **Credentials:** read inside the test method from the environment
  variables `RESTFUL_BOOKER_USERNAME` and `RESTFUL_BOOKER_PASSWORD`, never
  from system properties or source code. A missing or blank variable is a
  hard failure before any HTTP request; the message names the variable, not
  its value.
- **Token:** a local variable of the test invocation, passed only to
  `patchBooking`.
- **Fixtures:** two independent `BookingFixture` instances, using the record
  unchanged. The original fixture is Lia Eloria, `totalprice` 475,
  `depositpaid` true, 2027-03-10 to 2027-03-15 and `additionalneeds`
  `Breakfast-<UUID>`. The updated fixture defines all seven expected values
  again as literals, with `depositpaid` false. Its `requestBody` is exactly
  `{"depositpaid":false}`.
- **Run marker:** one UUID per invocation, generated before any request.
- **Hard preconditions:** the original `depositpaid` is true and the updated
  one is false; the six other expected fields are identical, with
  `totalprice` compared exactly using `BigDecimal.compareTo`; both expected
  `additionalneeds` values carry the marker; the marker occurs exactly once
  in the POST body; the POST body requests `depositpaid` true; and the PATCH
  body is exactly the intended JSON, a single field `depositpaid` with the
  JSON boolean false.

| Stage | Operation | Verification |
|---|---|---|
| 1–2 | `POST /auth` | redacted structure check, no `reason`, cookie-safe nonblank token |
| 3–4 | `POST /booking` | structure, positive `bookingid`, nested `booking` vs original fixture |
| 5–6 | `GET /booking/{id}` (baseline) | root object vs original fixture |
| Gate | `baseline.assertAll()` | PATCH is never sent after any recorded Phase A failure |
| 7–8 | `PATCH /booking/{id}` with `{"depositpaid":false}` | redacted structure check, root object vs updated fixture |
| 9–10 | `GET /booking/{id}` (final) | root object vs updated fixture |

Expected `depositpaid` sequence:

| Response | `depositpaid` |
|---|---|
| POST | true |
| Baseline GET | true |
| PATCH | false |
| Final GET | false |

Two independent `SoftAssert` instances with separate try/catch boundaries
divide the flow. Phase A (stages 3–6) uses `baseline`, which is also passed,
still empty, to the authentication boundary. Phase B (stages 7–10) uses
`afterUpdate`. Each phase's `assertAll()` sits outside its own try/catch, so
failures are never reported twice. A later hard failure keeps the soft
failures already recorded in the same phase.

PATCH addresses only the booking ID created and verified in the same
invocation. There is no hardcoded ID, no retry and no DELETE. The field
checks reuse `verifyBookingFields`: exact JSON types, missing versus `null`
distinguished, `YYYY-MM-DD` dates, and an exact `BigDecimal` comparison for
`totalprice`.

A successful PATCH response alone is not evidence of persistence. It only
shows what the server returned for that request. The final GET retrieves the
stored record separately and must also show `depositpaid` false with the six
other fields unchanged. Without the baseline gate, a booking stored with
`depositpaid` false from the start would let the update checks pass
trivially.

Diagnostic redaction for authentication and authenticated handling:

- `requestAuthToken` and `patchBooking` catch `AssertionError | Exception`
  and throw a `RedactedRequestFailure` that carries only a fixed description
  and the exception class names along the cause chain. It has no original
  message and no cause, and suppression is disabled.
- `requireRedactedJsonObjectResponse` reports only the context, the numeric
  status code, a fixed failure category and exception class names.
- Authentication diagnostics and the structural failure diagnostics of the
  authenticated PATCH response are redacted in this way. They are designed
  not to contain credentials, the token, the cookie, the `reason` value or
  response content.
- Business-field assertion messages are ordinary diagnostics. As implemented
  by `verifyBookingFields()`, they can show individual synthetic booking-field
  values, including in the PATCH field validation, as in API-001 and API-002.
- Complete response bodies are not intentionally logged. The redaction is a
  design measure for the identified sensitive paths, not an absolute
  guarantee against every possible third-party exception or unexpected
  response value.

### Independent code review

Corrections made before the first execution:

- **Redaction boundary:** `AssertionError` is now caught alongside
  `Exception` in the sensitive request helpers. Authentication diagnostics no
  longer copy third-party assertion messages. The PATCH response uses the
  redacted structural check.
- **Single body read:** an `asByteArray()` call that relied on assumed
  response caching was removed. Each body is now read once, through the
  existing `requireJsonObjectResponse()`.
- **Cookie length:** an upper bound of 4096 characters, wrongly derived from
  RFC 6265 section 6.1, was removed. The section 4.1.1 cookie-octet
  restriction and the nonempty check remain.

### Controlled persistence failure experiment

The five request call sites were temporarily replaced with in-memory REST
Assured `ResponseBuilder` responses (HTTP 200, `application/json`), and
credential acquisition was bypassed. The responses were:

- an authentication response with a harmless synthetic token;
- a POST response with synthetic booking ID 913 and the original booking;
- a baseline GET with the original booking (`depositpaid` true);
- a PATCH response with the same full booking, changing only `depositpaid`
  to false;
- a final GET that returned the original booking again (`depositpaid`
  true).

Temporary hard checks confirmed:

- the deposit sequence true, true, false, true;
- identical non-deposit fields and JSON types;
- the preserved marker and ID 913;
- by scanning the source at runtime, that no active live request call or
  environment read remained.

Fixtures, stage names, validation helpers, the baseline gate, catch
boundaries and both `SoftAssert` instances were unchanged.

All preceding validations passed, including Stage 8. Exactly one soft
assertion failed, raised by the original final `afterUpdate.assertAll()` at
line 188 of the temporary experimental version:

`API-003 [Stage 10 - GET /booking/913 final response]: field 'depositpaid'
expected false (boolean) but found true (boolean)`

The experiment made no live API requests and read no credentials. All
temporary changes were then removed. The restored source was verified and
was recompiled before the recovery run (owner-reported: 32 test sources).
This was an intentional test-sensitivity experiment, not a defect observed
in the live application.

### Execution history

| # | Run (PT, Dec 25) | Scope | Result | TestNG | Surefire | Maven |
|---|---|---|---|---:|---:|---:|
| 1 | 10:50:52–10:50:54 | First live API-003 execution | 1/1 passed | method 1495 ms; suite 1521 ms | testcase 1.497 s; class 1.758 s | 5.304 s |
| 2 | 11:53:53 | Controlled persistence failure | 1 intentional failure | method 220 ms; suite 248 ms | testcase 0.223 s; class 0.506 s | 11.337 s |
| 3 | 12:09:21–12:09:23 | API-003 recovery | 1/1 passed | method 1432 ms; suite 1462 ms | testcase 1.431 s; class 1.702 s | 4.846 s |
| 4 | 12:16:43–12:16:45 | Combined API regression | 3/3 passed | API-001 875 ms; API-002 393 ms; API-003 487 ms; suite 1778 ms | 2.010 s | 3.631 s |
| 5 | 12:42:45–12:44:04 | Final regular regression | 35/35 passed | suite 79.035 s | 79.418 s | 01:20 min |

All five runs had zero errors and zero skipped tests. The Surefire fork IDs
were `10-50-51_186`, `11-53-51_861`, `12-09-21_119`, `12-16-43_440` and
`12-42-45_110` (each prefixed `2026-12-25T` and suffixed `-jvmRun1`). Maven
totals for runs 1–4 are owner-reported; run 5's total was observed in its
console output. Durations are per method or per suite and cannot be split
into individual HTTP request times.

### Combined API regression

All three scenarios passed in one Surefire fork (`jvmRun1`), in the observed
order API-001, API-002, API-003. Timestamps are recorded to the second only.
The method durations add up to 1755 ms, less than the 1778 ms suite
duration, which is consistent with sequential execution. No interference was
observed. All static fields are immutable, the tests do not modify REST
Assured global settings, and the token cookie is sent only by API-003's
PATCH.

Based on the successful code paths, the run made 11 logical HTTP calls:
API-001 made 2, API-002 made 4 and API-003 made 5. It created four synthetic
bookings. There were ten booking response validations of seven fields each
(API-001 2, API-002 4, API-003 4), giving 70 business-field value
comparisons. These figures are different from the 3 TestNG test invocations
and from the total number of assertions, which also include structural,
identity, precondition and token checks. Network traffic was not
independently captured.

Compared with the December 24 combined run (2 tests; Surefire 2.930 s;
Maven 5.101 s), this run included one more test and was shorter at every
measured level. No cause is attributed.

### Regular regression isolation

The baseline is unchanged: 35 invocations across 18 classes (AV-005 ×3,
AV-011 ×2, AV-014 ×9, AV-015 ×6, `WebFormTest` ×2 and 13 classes ×1). All 34
browser setUp/tearDown pairs passed; `EnvironmentSmokeTest` requires no
browser. API-001, API-002 and API-003 remained excluded, as did AV-009
(`FlightSelectionIntegrityCheck`) and AV-017 (`CardTypeAccessibilityCheck`).
AV-011, AV-012, AV-014 (9/9), AV-015 (6/6) and AV-016 passed. AV-015 INT-02
took 1692 ms.

| Regular regression | TestNG suite | Surefire suite | Maven |
|---|---:|---:|---:|
| Checkpoint 027, run 9 | 68.738 s | 69.242 s | 01:10 min |
| Checkpoint 028, run 5 | 79.035 s | 79.418 s | 01:20 min |

The TestNG suite took 10297 ms longer. The first `BrowserSmokeTest` setUp
took 10278 ms. These are observations only: the first setUp duration of the
previous run was not established for this comparison, and the difference is
not attributed to API-003, which did not take part in either run.

### Report evidence and freshness

- **Current XML:** `testng-results.xml`, `TEST-TestSuite.xml` and the 18
  regular `junitreports` files belong to run 5 (fork
  `2026-12-25T12-42-45_110-jvmRun1`).
- **Retained per-class reports:**
  - `TEST-com.eloria.api.BookingPartialUpdateIT.xml` and its `.txt` summary
    are from run 3 (fork `2026-12-25T12-09-21_119-jvmRun1`; testcase 1.431 s,
    class 1.702 s).
  - The `junitreports` files for all three API classes are from run 4
    (12:16:45; 0.875 s, 0.393 s and 0.487 s).
- **Historical XML, verified before replacement:**
  - runs 1 and 2;
  - the original `testng-results.xml` of run 3;
  - run 4's suite-level reports (`testng-results.xml`,
    `TEST-TestSuite.xml`), which run 5 replaced.
- **Owner-reported console output:** the Maven totals of runs 1–4 and the
  recompilation count.

Both `testng-failed.xml` copies belong to the intentional 11:53 experiment
and list `BookingPartialUpdateIT.verifyPartialBookingUpdateAndDataIntegrity`.
TestNG writes these files only for failing runs, so the later passing runs
left them in place. The restored live method has the same name as the
experimental one, so rerunning those failure suites would invoke the
restored live implementation. If the credential environment variables were
missing or blank, the test would stop before any HTTP request. If the
preconditions and credential checks passed, the live authentication flow
would begin. The historical suites would not recreate the controlled
in-memory experiment.

### Security considerations and limitations

Keyword-based inspections of the run reports found no credentials,
authentication payloads, tokens, cookie contents or credential properties.
The actual credential values were not accessed for comparison, so this
inspection does not prove their absence. With the inspected project
configuration, the reviewed Surefire reports recorded system properties but
no environment variables, and nothing in the test code prints credentials or
the token. This is not a guarantee for every possible Surefire configuration
or reporting mechanism. This log contains no credentials, tokens, cookie
contents or authentication payloads.

Restful Booker is a shared public environment. Synthetic bookings are not
deleted. Live booking IDs were not recorded in the reviewed passing-run
reports. The synthetic booking ID 913 was used deliberately and recorded in
the controlled experiment's diagnostic. Individual HTTP response times
were not recorded. A successful final GET demonstrates persistence at the
time of retrieval only. The existing SLF4J no-provider warning and the
Chrome CDP 159/158 compatibility warning remain. No new application defect
was established. BD-001 and BD-002 remain open and unchanged.

## Checkpoint 029 — December 26, 2026 (Pacific Time)

**API-004 — Booking Update Isolation and Cross-Record Data Integrity
Verification**

**Status:** API-004 passed live, in its recovery run and in a combined run
with API-001, API-002 and API-003. A controlled experiment confirmed that it
detects an update that also corrupts a second booking. The regular regression
passed 35/35 without the API tests. No application defect was established.

### Implementation and Git history

Owner-verified commit sequence: `38a7b8c` → `b0dfe4e`.

| Commit | Message | Changes |
|---|---|---|
| `b0dfe4ece9ae096c2f6d45728ced70ad6c1b6137` | Add API-004 booking update isolation and cross-record data integrity verification | new `src/test/java/com/eloria/api/BookingUpdateIsolationIT.java` |

The parent is `38a7b8cd624d79b47419846bde6e0698ad984fa0`. The commit was made
on December 26, 2026, at 13:17:34 PT: 1 file changed, 344 insertions, 0
deletions. Owner-verified: the committed Git blob
`f652e261875de996d3c05291e5bd1a4c54bddc92` matches the approved source, and
the working tree was clean after the commit. Local `main` was one commit
ahead of `origin/main`; GitHub publication was pending when this entry was
prepared. `BookingFixture.java`, `BookingApiSupport.java`, API-001 to API-003,
`pom.xml` and the Surefire configuration are unchanged. No dependency was
added.

### Business risk and test design

A backend fault could apply an update to more than the addressed record, for
example to every booking with the same guest, dates and price. API-002
verifies isolation at creation and retrieval but never updates a booking.
API-003 updates a booking but verifies only that one record. Neither
deliberately checks that an update leaves a second, nearly identical booking
untouched.

`BookingUpdateIsolationIT` creates two bookings that differ only in
`additionalneeds`: Lia Eloria, `totalprice` 475, `depositpaid` true,
2027-03-10 to 2027-03-15, with `Breakfast-<UUID>-A` and `Breakfast-<UUID>-B`.
One UUID is generated per invocation, before any request. The distinct
suffixes make each record identifiable; the shared UUID separates the run
from earlier ones.

- **Fixtures:** original A, original B and updated A are independent
  `BookingFixture` instances with literal expected values. The POST bodies are
  separate literal text blocks. Updated A's `requestBody` is the approved
  single-field update: only `depositpaid` is changed, to the JSON boolean
  false. No expected value is derived from a response.
- **Hard preconditions before any request:** both original deposits true and
  updated A false; both prices exactly 475 (`BigDecimal.compareTo`); A and B
  expectations differ only in `additionalneeds`; distinct markers, each in its
  own POST body exactly once and absent from the other; both POST bodies
  request `depositpaid` true; the bodies differ only in `additionalneeds`;
  updated A keeps the six non-deposit fields; the PATCH body is one JSON
  boolean field, `depositpaid` false.
- **Credentials and token:** handled exactly as in API-003. Both environment
  variables are read inside the test method, a missing or blank value fails
  before any HTTP request, and the token is local and sent only with the PATCH.
- **Reuse:** all requests, structural checks, redacted diagnostics, field
  checks and failure aggregation come from `BookingApiSupport`. All seven
  business fields are compared with exact JSON types.

| Stage | Booking | Operation | Verified against |
|---|---|---|---|
| 1–2 | — | `POST /auth` | redacted structure check, token rules |
| 3–4 | A | `POST /booking` | original A; positive ID-A |
| 5–6 | B | `POST /booking` | original B; positive ID-B |
| 7 | — | identity check (hard) | IDs positive and distinct |
| 8–9 | B | `GET` baseline | original B |
| 10–11 | A | `GET` baseline | original A |
| Gate | — | `baseline.assertAll()` | PATCH never sent after a baseline failure |
| 12–13 | A | `PATCH` (only `depositpaid`, to false) | updated A (redacted structure check) |
| 14–15 | B | `GET` final | original B |
| 16–17 | A | `GET` final | updated A |

Expected `depositpaid` transitions:

| Record | Creation | Baseline GET | PATCH response | Final GET |
|---|---|---|---|---|
| Booking A | true | true | false | false |
| Booking B | true | true | — | true |

The `baseline` and `afterUpdate` `SoftAssert` instances have separate
try/catch boundaries, with each `assertAll()` outside its boundary. A later
hard failure keeps the soft failures already recorded. A Booking B field
mismatch does not stop the run, so Booking A is still verified and
independent failures are reported together.

### Independent review correction

The PATCH body precondition used `assertEquals`, whose message would contain
the complete expected body and could add the actual one on failure. It was
replaced by an exact `PATCH_BODY.equals(...)` comparison inside `assertTrue`,
with the message "PATCH request body must match the approved single-field
update (body not shown)". The subsequent JSON structure and boolean-type
check was kept unchanged.

### Execution history

| # | Run (PT, Dec 26) | Scope | Result | TestNG | Surefire | Maven |
|---|---|---|---|---:|---:|---:|
| 1 | 10:19:28 | First live API-004 execution | 1 failure (Stage 2) | method 1271 ms; suite 1298 ms | testcase 1.273 s; class 1.533 s | 4.730 s |
| 2 | 10:33:09 | Live re-execution | 1/1 passed | method 1465 ms; suite 1491 ms | testcase 1.466 s; class 1.715 s | 3.398 s |
| — | 11:48:58 | Offline `test-compile` of the experiment | BUILD SUCCESS, 33 test sources | — | — | 2.746 s |
| 3 | 11:53:30 | Controlled cross-record corruption | 1 intentional failure | method 257 ms; suite 286 ms | testcase 0.259 s; class 0.569 s | 1.997 s |
| 4 | 12:54:29 | Restored API-004 recovery | 1/1 passed | method 2162 ms; suite 2189 ms | testcase 2.162 s; class 2.449 s | 6.493 s |
| 5 | 12:58:22 | Combined API regression | 4/4 passed | suite 3392 ms | 3.675 s | 5.542 s |
| 6 | 13:14:51 | Final regular regression | 35/35 passed | suite 156.859 s | 157.295 s | 02:39 min |

Times in the second column are the owner-reported completion times. All runs
had zero errors and zero skipped tests. The Surefire fork IDs were
`10-19-25_900`, `10-33-07_359`, `11-53-29_039`, `12-54-26_179`,
`12-58-17_504` and `13-12-13_267` (each prefixed `2026-12-26T` and suffixed
`-jvmRun1`). All Maven totals and the compilation record are owner-reported.

**Run 1.** The failure was raised by the `reason` check in
`requireAuthToken`: `API-004 [Stage 2 - POST /auth response]: authentication
rejected: field 'reason' is present (value not shown)`. The HTTP 200 status,
the JSON media type and the JSON object structure had been validated before
it. Only the authentication request was sent; no booking was created and no
PATCH was sent. The authentication code paths of API-003 and API-004 are
identical. The precise cause of the rejection remains unconfirmed.

**Run 2.** Before this run, the owner changed the local credential input from
`Get-Credential` to direct masked `Read-Host` input. No Java source changed
between runs 1 and 2. This change is recorded as the only known difference;
it is not proven to be the root cause.

### Controlled failure experiment

All eight live call sites were temporarily replaced with in-memory REST
Assured `ResponseBuilder` responses (HTTP 200, `application/json;
charset=utf-8`), served strictly in order. Credential acquisition was
bypassed: no environment variable was read and no HTTP request was sent. The
synthetic IDs were 913 (Booking A) and 914 (Booking B), with a harmless
synthetic token. Both per-invocation markers were kept.

All responses were correct except the final `GET /booking/914`, which
returned Booking B with `depositpaid` false instead of true. Temporary hard
checks confirmed the response structures, IDs, markers and deposits; that
this was the only unintended business-field difference; that no active live
call or environment read remained in the source; and that all eight
responses had been served. Fixtures, business assertions, shared helpers,
stage numbering, the baseline gate, both `SoftAssert` instances, exception
aggregation and the final `assertAll()` were unchanged.

Exactly one mismatch was reported, raised by the original
`afterUpdate.assertAll()` at line 288 of the experimental source:

`API-004 [Booking B - Stage 15 - GET /booking/914 final response]: field
'depositpaid' expected true (boolean) but found false (boolean)`

**Direct XML evidence:** a single `AssertionError` from `SoftAssert.assertAll`
at that line, containing one message, with no hard-failure wrapper, no cause
and no safeguard failure. **Code-based inference:** the final `assertAll()`
can only be reached after the Phase B try block completed and the
served-count safeguard passed. Stage 17 therefore ran and recorded no
mismatch, so Booking A passed its final validation. The XML has no per-stage
trace that records Stage 17 by itself.

This demonstrated test sensitivity. No application defect was established.

### Exact restoration

All temporary blocks T1–T14 were removed: the experimental source of 617
lines became the restored implementation of 344 lines. Source inspection
confirmed that no simulation code, synthetic ID or helper remained, that all
eight live call sites and both environment variable reads were restored, and
that both gates were unchanged. The owner verified the restoration by Git
blob and by normalized UTF-8 LF SHA-256 comparison
(`0fbec4296ecf814d17009f968d3e88e8d0c505e6fe05ee905504c97f665ef8d6`). The
committed blob matched the approved source.

### Combined API regression

| Scenario | Method | TestNG | Status |
|---|---|---:|---|
| API-001 | `verifyBookingResponseAndDataIntegrity` | 1570 ms | PASS |
| API-002 | `verifyBookingIsolationAndDataIntegrity` | 430 ms | PASS |
| API-003 | `verifyPartialBookingUpdateAndDataIntegrity` | 561 ms | PASS |
| API-004 | `verifyBookingUpdateIsolationAndDataIntegrity` | 800 ms | PASS |

All four ran once each in one reported Surefire fork,
`2026-12-26T12-58-17_504-jvmRun1`. The SLF4J warning appeared once. API-001
and API-002 ran first and second. API-003 and API-004 both started at
12:58:20, and timestamps are recorded to the second only, so their order was
not independently established. The method durations add up to 3361 ms, within
the 3392 ms suite duration, which is consistent with sequential execution. No
interference was observed in this execution.

Calculated from the successful code paths, not captured network traffic:

| Figure | API-001 | API-002 | API-003 | API-004 | Total |
|---|---:|---:|---:|---:|---:|
| Logical HTTP calls | 2 | 4 | 5 | 8 | 19 |
| Authentication requests | 0 | 0 | 1 | 1 | 2 |
| Booking creations | 1 | 2 | 1 | 2 | 6 |
| GET requests | 1 | 2 | 2 | 4 | 9 |
| PATCH requests | 0 | 0 | 1 | 1 | 2 |
| Booking response validations | 2 | 4 | 4 | 7 | 17 |
| Business-field value comparisons | 14 | 28 | 28 | 49 | 119 |

These figures differ from the 4 TestNG invocations and from the total number
of assertions, which also include structural, identity, precondition and
token checks.

### Regular regression isolation

The baseline is unchanged: 35 invocations across 18 classes (AV-005 ×3,
AV-011 ×2, AV-014 ×9, AV-015 ×6, `WebFormTest` ×2 and 13 classes ×1). All 34
browser setUp/tearDown pairs passed; `EnvironmentSmokeTest` ran without a
browser lifecycle. The four API tests were excluded, as were AV-009
(`FlightSelectionIntegrityCheck`) and AV-017 (`CardTypeAccessibilityCheck`).
AV-011 (2/2), AV-012, AV-014 (9/9), AV-015 (6/6) and AV-016 passed.

| Regular regression | TestNG suite | Surefire suite | Maven |
|---|---:|---:|---:|
| Checkpoint 028, run 5 | 79.035 s | 79.418 s | 01:20 min |
| Checkpoint 029, run 6 | 156.859 s | 157.295 s | 02:39 min |

The TestNG suite took 77.824 s longer. AV-015 INT-02 took 45549 ms and INT-03
took 24913 ms. In the December 25 run they took 1692 ms and 1842 ms; both
figures were independently confirmed in that run's original regression
verification report, but only the INT-02 figure was included in the
Checkpoint 028 entry. Together the two cases took 66.928 s more,
approximately 86.0% of the TestNG suite increase. Both passed, and their
reports contain only the usual CDP warning. The remaining 10.896 s difference
was not itemized. The first `BrowserSmokeTest` setUp took 5225 ms (10278 ms
in Checkpoint 028). These are observations only; no cause is attributed, and
the API tests did not take part in either run.

### Report archiving and lessons

Before later Maven runs, the reports of a run were copied into local
timestamped snapshots under `target/`:

- `target/api004-recovery-20261226-125802523/`: run 4 (`testng-results.xml`,
  class report; fork `12-54-26_179`);
- `target/api-combined-20261226-131210850/`: run 5 (`testng-results.xml`,
  `TEST-TestSuite.xml`; fork `12-58-17_504`).

Surefire and TestNG overwrite the suite-level reports on every run. The
snapshots preserve both original XML reports of runs 4 and 5, which is the
complete archived evidence for those executions. Without them, only partial
evidence would remain after run 6: the retained class-level report of run 4
and the four API `junitreports` files of run 5, but neither run's original
`testng-results.xml` and, for run 5, no `TEST-TestSuite.xml`. The snapshots
also separate verified evidence from stale files in
`target/surefire-reports/`:

- **Current:** `testng-results.xml`, `TEST-TestSuite.xml` and the 18 regular
  `junitreports` files belong to run 6.
- **Retained per-class reports:** the API class reports are from earlier
  single-class runs (API-004 from run 4), and the four API `junitreports`
  files are from run 5.
- **Stale failure suite:** `testng-failed.xml` lists
  `BookingUpdateIsolationIT.verifyBookingUpdateIsolationAndDataIntegrity`
  from run 3. TestNG writes it only for failing runs, so passing runs left it
  in place.

The restored live method has the same name as the experimental one, so
rerunning that historical failure suite would execute the current live
implementation, with credential reads and real HTTP requests. It would not
recreate the in-memory experiment.

### Limitations and defect status

- Restful Booker is a shared public practice environment; other clients can
  change or delete records during a run.
- Synthetic bookings are not deleted.
- Each read is assumed to reflect the preceding write immediately; eventual
  consistency is not handled.
- Only two bookings take part in API-004, so an update reaching some other,
  unrelated booking would not be detected.
- Only `depositpaid` is updated; the PATCH response carries no booking ID.
- No concurrency testing was performed.
- A successful final GET demonstrates persistence at the time of retrieval
  only, not long-term persistence.
- Network traffic was not independently captured; individual HTTP response
  times were not recorded.
- The redaction is a design measure for identified sensitive paths, not an
  absolute guarantee.
- This checkpoint omits credentials, tokens, cookie contents, authentication
  payloads and complete request bodies.
- The existing SLF4J no-provider warning and the Chrome CDP 159/158
  compatibility warning remain.
- No new application defect was registered. BD-001 and BD-002 remain open
  and unchanged.

## Checkpoint 030 — December 26, 2026 (Pacific Time)

**API-005 — Sequential Booking Updates and Data Integrity Verification**

**Status:** API-005 passed its first live run, its recovery run and the
combined run with API-001 through API-004. In a controlled experiment,
both simulated PATCH responses showed 575. The test detected 475 on the
final GET. The regular regression passed 35/35 without the API tests.
No application defect was established.

### Implementation and Git history

| Commit | Message | Changes |
|---|---|---|
| `d18ebb49d9fcf0469037d8d8a93b6fc0ca6cb974` | Add API-005 sequential booking updates and data integrity verification | new `src/test/java/com/eloria/api/BookingSequentialUpdateIT.java` |

The parent is `78b8e8219ccceb798753483ef208be2e85448daa`, the Checkpoint 029
documentation commit. The commit changed 1 file: 318 insertions, 0
deletions. Owner-verified: the committed Git blob
`f89a9678131f4749a26550d0fbdbe15166b3d199` and the LF-normalized SHA-256
`08397b9319a64c956f17efbd1164eceb756b2ff2cb3721dccb1d81d6646158ae` match the
approved source, and the working tree was clean after the commit. Local
`main` was one commit ahead of `origin/main`; GitHub publication had not been
confirmed when this entry was prepared. `BookingFixture.java`,
`BookingApiSupport.java`, API-001 to API-004, `pom.xml` and the Surefire
configuration are unchanged. No dependency was added.

### Business risk and test design

A booking can be changed by several partial updates in sequence, for example
a price correction followed by a deposit confirmation. A backend fault could
apply the second update to a stale copy of the record: the new deposit would
be acknowledged correctly while the earlier persisted price change was
silently reverted. API-001 and API-002 never update a booking. API-003
verifies a single partial update. API-004 verifies that one update does not
reach a second booking. None of them applies two updates to the same booking
or checks that a later update preserves an earlier one.

`BookingSequentialUpdateIT` creates one synthetic booking and updates it
twice. Three expected states are defined independently, as literal
`BookingFixture` instances:

| State | Reached by | `totalprice` | `depositpaid` |
|---|---|---:|---|
| 1 — Original | `POST /booking` | 475 | false |
| 2 — After price update | first PATCH: only `totalprice`, JSON number 575 | 575 | false |
| 3 — After deposit update | second PATCH: only `depositpaid`, JSON boolean true | 575 | true |

The other five business fields are identical in all three states: Lia
Eloria, 2027-03-10 to 2027-03-15, and `additionalneeds` `Breakfast-<UUID>`.
One UUID run marker is generated per invocation, before any request, and
shared by all three states.

- **Independent expectations:** no expected value is derived from a server
  response; only the booking ID and the token are taken from the server.
- **Field checks:** all seven business fields are compared with exact JSON
  types through `BookingApiSupport.verifyBookingFields`; `totalprice` is
  compared exactly as a `BigDecimal`, without floating point.
- **Hard preconditions before any request:** the intended prices and deposit
  sequence; exactly one changed field per transition; the run marker in all
  three states and exactly once in the POST body; the POST body requests
  price 475 and deposit false; each PATCH body is the approved single-field
  update, checked by exact comparison with a "(body not shown)" message and
  by JSON structure and type.
- **Second PATCH without `totalprice`:** if the deposit update also sent the
  price, the second request could restore a lost price and mask the fault.
  A precondition requires that the second PATCH body does not contain
  `totalprice`.
- **Three `SoftAssert` instances:** `baseline`, `afterPriceUpdate` and
  `afterDepositUpdate`, each with its own try/catch boundary and its
  `assertAll()` outside that boundary. A hard failure inside a boundary is
  rethrown together with the field failures already recorded in that phase.
- **Credentials and token:** handled as in API-003 and API-004. Both
  environment variables are read inside the test method, a missing or blank
  value fails before any HTTP request, and the token stays local and is sent
  only with the two PATCH requests.
- **Reuse:** requests, structural checks, redacted PATCH diagnostics, field
  checks and failure aggregation come from the existing `BookingApiSupport`
  and `BookingFixture`. No existing test or shared class was changed.

| Stage | Operation | Verified against |
|---|---|---|
| 1–2 | `POST /auth` | redacted structure check, token rules |
| 3–4 | `POST /booking` | State 1; positive booking ID |
| 5–6 | `GET` baseline | State 1 |
| Gate 1 | `baseline.assertAll()` (line 138) | first PATCH never sent after a baseline failure |
| 7–8 | `PATCH` (only `totalprice`, to 575) | State 2 (redacted structure check) |
| 9–10 | `GET` intermediate | State 2 |
| Gate 2 | `afterPriceUpdate.assertAll()` (line 160) | second PATCH never sent unless the price update persisted |
| 11–12 | `PATCH` (only `depositpaid`, to true) | State 3 (redacted structure check) |
| 13–14 | `GET` final | State 3 |
| Final | `afterDepositUpdate.assertAll()` (line 178) | reports all Stage 11–14 field failures |

Calculated from the successful code path: 7 logical HTTP calls, 6 booking
response validations and 42 business-field comparisons (6 × 7).

### Compilation and execution history

| # | Completed (PT, Dec 26) | Scope | Result | TestNG | Surefire | Maven |
|---|---|---|---|---:|---:|---:|
| — | 16:13:52 | Offline `test-compile` of the original | BUILD SUCCESS, 34 test sources, Java target 21 | — | — | 9.854 s |
| 1 | 16:18:02 | First live API-005 execution | 1/1 passed | method 1537 ms; suite 1563 ms | testcase 1.537 s; class 1.805 s | 5.430 s |
| — | 17:09:25 | Offline `test-compile` of the experiment | BUILD SUCCESS, 34 test sources | — | — | 2.026 s |
| 2 | 17:11:40 | Controlled lost-price simulation | 1 expected failure; exit code 1 | method 202 ms; suite 230 ms | testcase 0.205 s; class 0.469 s | 1.652 s |
| 3 | 17:38:20 | Restored API-005 recovery | 1/1 passed | method 1378 ms; suite 1404 ms | testcase 1.379 s; class 1.623 s | 3.225 s |

The compilations executed no tests. All test runs had zero errors and zero
skipped tests. The Surefire fork IDs were `16-17-58_641`, `17-11-39_781` and
`17-38-17_736` (each prefixed `2026-12-26T` and suffixed `-jvmRun1`). For
the experimental compilation, the owner confirmed that both temporary nested
classes were compiled. Completion times, Maven totals and the compilation
records are owner-reported; the TestNG and Surefire figures were verified in
the XML reports.

### Controlled failure experiment

The experimental source (623 lines, Git blob
`65f1467859dd0a1c276e174d6657fed76c843dfc`) replaced all seven live call
sites with in-memory REST Assured `ResponseBuilder` responses (HTTP 200,
`application/json; charset=utf-8`), served strictly in order by seven
planned synthetic exchanges. Credential acquisition was bypassed, and the
reviewed experimental class contained no active live request call site. The
synthetic booking ID was 913, with a harmless synthetic token; the
per-invocation run marker was kept.

| Exchange | Simulated response | `totalprice` | `depositpaid` |
|---|---|---:|---|
| 1 | `POST /auth` | — | — |
| 2 | `POST /booking` (ID 913) | 475 | false |
| 3 | baseline `GET` | 475 | false |
| 4 | price update `PATCH` | 575 | false |
| 5 | intermediate `GET` | 575 | false |
| 6 | deposit update `PATCH` | 575 | true |
| 7 | final `GET` | **475** | true |

Only the final `totalprice` was corrupted. Temporary safeguards checked
the simulated data, operation order and consumption of all seven exchanges.
They checked booking ID 913 for GET and PATCH, the synthetic token for
both PATCH requests and the bodies for booking creation and both updates.
A source scan checked for known live call patterns and credential reads.
The original fixtures, business validators, stage labels, gates,
`SoftAssert` instances and error aggregation were unchanged.

Exactly one mismatch was reported, raised by the original
`afterDepositUpdate.assertAll()` at line 270 of the experimental source:

`API-005 [Stage 14 - GET /booking/913 final response]: field 'totalprice'
expected 575 (number) but found 475 (number)`

**Direct XML evidence:** one `AssertionError` from `SoftAssert.assertAll` at
that line, containing one message, with no hard-failure wrapper, no cause, no
safeguard failure, no configuration failure, no error and no skipped test.
**Code-based inference:** line 270 can only be reached after Gate 1 and Gate
2 passed, the Stage 11–14 try block completed and
`simulation.assertAllServed()` passed. Stages 1–13 therefore recorded no
mismatch: both PATCH responses were accepted as correct and the intermediate
GET returned price 575. By source-derived analysis, 41 of the 42
business-field comparisons matched and one did not. The XML contains no
per-stage trace.

The experiment demonstrated sensitivity to the injected fault; it did not
establish an application defect. Of the eight failure modes reviewed before
the experiment, only mode (e), the lost price update in the final record,
was exercised. The other seven have not been tested as controlled
simulations.

### Exact restoration

All temporary components T1a–T1d and T2–T13 were removed bottom-up, and the
original lines retained in the `// ORIGINAL:` comments were restored with
only the prefix removed. The 623-line experimental source became the
318-line original. Source inspection confirmed that no temporary import,
simulation constant, helper, synthetic exchange, marker or synthetic booking
ID remained; that both environment variable reads and all seven live call
sites were restored; and that both gates and the final assertion were back
at lines 138, 160 and 178. The owner and Lia independently confirmed the
original Git blob and LF-normalized SHA-256. The recovery run then passed.

The sequence was GREEN (first live pass), RED (expected controlled failure)
and GREEN (recovery pass on the exact original source).

### Combined API regression

Completed at 18:03:08 PT: 5/5 passed, 0 failures, 0 errors, 0 skipped. One
invocation per expected API class ran in one Surefire fork,
`2026-12-26T18-03-04_408-jvmRun1`. TestNG suite 3133 ms; Surefire suite
3.375 s; Maven 5.003 s (owner-reported).

| Scenario | Method | TestNG | Status |
|---|---|---:|---|
| API-001 | `verifyBookingResponseAndDataIntegrity` | 884 ms | PASS |
| API-002 | `verifyBookingIsolationAndDataIntegrity` | 383 ms | PASS |
| API-003 | `verifyPartialBookingUpdateAndDataIntegrity` | 471 ms | PASS |
| API-004 | `verifyBookingUpdateIsolationAndDataIntegrity` | 740 ms | PASS |
| API-005 | `verifySequentialBookingUpdatesAndDataIntegrity` | 630 ms | PASS |

The SLF4J warning appeared once. API-001 and API-002 ran first and second.
The later start and end times coincide at one-second resolution; if
execution was sequential, only the order API-003, API-005, API-004 fits all
timestamps, but this order was not independently established. The method
durations add up to 3108 ms, within the 3133 ms suite duration, which is
consistent with sequential execution.

Calculated from the reviewed source, not captured network traffic:

| Figure | API-001 | API-002 | API-003 | API-004 | API-005 | Total |
|---|---:|---:|---:|---:|---:|---:|
| Authentication requests | 0 | 0 | 1 | 1 | 1 | 3 |
| Booking creations | 1 | 2 | 1 | 2 | 1 | 7 |
| Booking retrievals | 1 | 2 | 2 | 4 | 3 | 12 |
| Partial updates | 0 | 0 | 1 | 1 | 2 | 4 |
| Logical HTTP calls | 2 | 4 | 5 | 8 | 7 | 26 |
| Booking response validations | 2 | 4 | 4 | 7 | 6 | 23 |
| Business-field comparisons | 14 | 28 | 28 | 49 | 42 | 161 |

| Combined API run | Tests | HTTP calls | Validations | Comparisons | TestNG suite | Surefire suite | Maven |
|---|---:|---:|---:|---:|---:|---:|---:|
| Checkpoint 029, run 5 | 4 | 19 | 17 | 119 | 3392 ms | 3.675 s | 5.542 s |
| Checkpoint 030 | 5 | 26 | 23 | 161 | 3133 ms | 3.375 s | 5.003 s |

The run with one more test was shorter at each measured level. This is a
single comparison against a shared public service; no performance
improvement is claimed.

### Regular regression and isolation

Completed at 18:14:28 PT: 35/35 passed, 0 failures, 0 errors, 0 skipped, in
fork `2026-12-26T18-13-17_840-jvmRun1`. TestNG suite 69532 ms; Surefire
suite 69.876 s; Maven 01:11 min (owner-reported). The scope is unchanged: 35
invocations across 18 classes (AV-005 ×3, AV-011 ×2, AV-014 ×9, AV-015 ×6,
`WebFormTest` ×2 and 13 classes ×1), with 34 successful browser
setUp/tearDown pairs; `EnvironmentSmokeTest` ran without a browser
lifecycle. No API integration test ran, and neither did AV-009
(`FlightSelectionIntegrityCheck`) nor AV-017 (`CardTypeAccessibilityCheck`).
The `*IT` and `*Check` names fall outside the default Surefire inclusion
patterns. This project selects those classes explicitly with `-Dtest`.

### Performance observations

| Regular regression | TestNG suite | AV-015 INT-02 | AV-015 INT-03 | First `BrowserSmokeTest` setUp |
|---|---:|---:|---:|---:|
| Checkpoint 028 | 79.035 s | 1692 ms | 1842 ms | 10278 ms |
| Checkpoint 029 | 156.859 s | 45549 ms | 24913 ms | 5225 ms |
| Checkpoint 030 | 69.532 s | 1891 ms | 1528 ms | 4285 ms |

Compared with Checkpoint 029, the TestNG suite was 87.327 s shorter.
INT-02 and INT-03 together accounted for 67.043 s (76.8%) of the reduction.
The remaining 20.284 s was not itemized. All six AV-015 cases passed in
1469–1891 ms. TestNG durations totaled 50.317 s for test methods, 15.946 s
for setUp and 3.211 s for tearDown. Their sum was 58 ms below the suite
duration. The Checkpoint 029 slowdown did not recur. Its cause remains
unknown. There were no changes to timeouts, retries or performance
settings.

### Evidence preservation

Before each later Maven run, the owner copied both original XML reports of
the run into a local timestamped archive under `target/`:

| Archive | Run (fork) | Reports |
|---|---|---|
| `target/api005-first-live-20261226-161758641/` | first live (`16-17-58_641`) | `testng-results.xml`, API-005 class report |
| `target/api005-controlled-failure-20261226-171139781/` | controlled failure (`17-11-39_781`) | `testng-results.xml`, API-005 class report |
| `target/api005-recovery-20261226-173817736/` | recovery (`17-38-17_736`) | `testng-results.xml`, API-005 class report |
| `target/api-combined-20261226-180304408/` | combined API (`18-03-04_408`) | `testng-results.xml`, `TEST-TestSuite.xml` |

The class report is `TEST-com.eloria.api.BookingSequentialUpdateIT.xml`.
The owner verified each copy against its source by SHA-256. An existing
controlled-failure archive with identical content was reused instead of
being overwritten. The archives are local, under `target/`, and would be
deleted by `mvn clean`.

In `target/surefire-reports/`, `testng-results.xml` and `TEST-TestSuite.xml`
now belong to the 18:14 regular regression. Individual API class reports
come from earlier single-class runs. We did not inspect `testng-failed.xml`
for this checkpoint. It may still refer to the 17:11 experiment. Rerunning
that entry against the restored class would invoke the live test, which
reads credentials and can send real HTTP requests. The simulation has
been removed.

### Limitations and defect status

- Only sequential updates are verified; no concurrency testing was
  performed.
- Each read is assumed to reflect the preceding write immediately; eventual
  consistency is not handled.
- Restful Booker is a shared public practice environment; other clients can
  change or delete records during a run.
- Synthetic bookings are not deleted.
- The PATCH responses carry no booking ID.
- A successful final GET demonstrates persistence at the time of retrieval
  only.
- Network traffic was not independently captured; individual HTTP response
  times were not measured.
- The redaction is a design measure for identified sensitive paths, not an
  absolute guarantee.
- This checkpoint omits credentials, tokens, cookie contents, authentication
  payloads and complete request bodies.
- The existing SLF4J no-provider warning and the Chrome CDP 159/158
  compatibility warning remain.
- No new application defect was registered. BD-001 and BD-002 remain open
  and unchanged.

## Checkpoint 031 — December 27, 2026 (Pacific Time)

**API-006 — Booking Search Consistency Verification after a Last-Name Update**

**Status:** API-006 passed its first live run, its recovery run and the
combined run with API-001 through API-005. In a controlled experiment, a
simulated old-name search still returned the booking after a correct
last-name update; the test detected it at Stage 18. The regular regression
passed 35/35 without the API tests. No application defect was established.

### Implementation and Git history

| Commit | Message | Changes |
|---|---|---|
| `b7f605f1d22da57fc6dee3380374fc6ce63605d7` | Add API-006 booking search consistency verification after a last-name update | new `src/test/java/com/eloria/api/BookingSearchConsistencyIT.java`; modified `src/test/java/com/eloria/api/BookingApiSupport.java` |

The parent is `abfcc1a49831851d53b4865b571e88f95f7a7b28`, the Checkpoint 030
documentation commit. The commit changed 2 files: 397 insertions and 8
deletions, a net increase of 389 lines.

| File | Insertions | Deletions | Approved lines | Bytes | Git blob |
|---|---:|---:|---:|---:|---|
| `BookingApiSupport.java` | 70 | 8 | 638 | 30133 | `593f0bd98b42a01d24ddc5c6888a707eecd291cd` |
| `BookingSearchConsistencyIT.java` | 327 | 0 | 327 | 19163 | `f2b0dddc479e4c750bd89a6693cc38522aa8372c` |

Denys and Lia independently verified the approved source identities and
SHA-256 values before the commit, and the commit afterwards.
`BookingFixture.java`, API-001 to API-005, `pom.xml` and the Surefire
configuration are not part of the commit. No dependency was added. GitHub
publication is not recorded in this entry.

### Business risk and test design

In this scenario, a passenger's last name is corrected from Elroia to
Eloria. A direct lookup may show the corrected name while a search under
the old name still returns the same booking. A stale search index is one
possible explanation. The test observes the API responses and makes no
assumption about how the service implements search.

Each check answers a separate question.

| Observation | Evidence | What remains unknown |
|---|---|---|
| PATCH acknowledged | HTTP 200 and the expected updated fields | what a later read will return |
| Corrected name visible by ID | direct `GET /booking/{id}` | whether search reflects the change |
| Found under the new name | target ID occurs once for Eloria | whether Elroia also returns it |
| Absent under the old name | target ID occurs zero times for Elroia | whether later searches will agree |

A test that checks only the positive lookup under the new name still passes
when the booking is findable under both names. API-006 therefore searches
under both names before and after the update and expects the counts to be
reversed.

`BookingSearchConsistencyIT` creates one synthetic booking and corrects only
its last name. Two expected states are defined independently, as literal
`BookingFixture` instances: State 1 with lastname Elroia and State 2 with
lastname Eloria. The six other business fields are identical in both
states: firstname `Lia-<UUID>`, `totalprice` 475, `depositpaid` true,
2027-03-10 to 2027-03-15, and `additionalneeds` `Breakfast-<UUID>`. One
UUID run marker is generated before any request. The marked firstname
helps distinguish this run when the service applies the firstname filter.

- **Independent expectations:** no expected value is derived from a server
  response; only the booking ID and the token are taken from the server.
  All seven business fields are compared with exact JSON types through
  `BookingApiSupport.verifyBookingFields`.
- **Hard fixture preconditions before any request:** the two intended last
  names, different and neither containing the other in any letter case;
  only lastname changing between the states; the run marker in firstname
  and `additionalneeds` of both states; a creation body requesting Elroia,
  never Eloria, with the marker exactly twice in its intended places; and
  the approved single-field PATCH. The test checks the exact request text
  and verifies that the only field is `lastname` with the JSON string value
  `Eloria`. It also excludes the run marker and all other business fields.
  The precondition messages omit the request body.
- **Credentials and token:** handled as in API-003 to API-005. Both
  environment variables are read inside the test method, a missing or
  blank value fails before any HTTP request, and the token stays local and
  is sent only with the PATCH.
- **Searches:** `GET /booking` with both `firstname` and `lastname`
  supplied explicitly as query parameters, without a cookie or token.
- **Search-result checks:** the response must be HTTP 200 JSON with an
  array root. An empty array is valid. Each element must be an object with
  a positive integer `bookingid`. Finding the target never ends the scan.
  An invalid element fails immediately. The test counts every occurrence
  of the target ID to detect duplicates. Other valid IDs and their order
  do not affect the count.
- **Two `SoftAssert` instances:** `baseline` and `afterUpdate`. Structural
  problems (status, media type, body, JSON root, booking ID, array element)
  are hard failures; field mismatches and membership counts are soft. A
  hard failure inside a try/catch boundary is rethrown together with the
  failures already recorded in that phase.

| Stage | Operation | Verified against |
|---|---|---|
| 1–2 | `POST /auth` | redacted structure check, token rules |
| 3–4 | `POST /booking` | State 1; positive booking ID |
| 5–6 | `GET` baseline | State 1 |
| 7–8 | search firstname + Elroia | booking found exactly once |
| 9–10 | search firstname + Eloria | booking not found |
| Gate | `baseline.assertAll()` (line 148) | PATCH never sent after a baseline failure |
| 11–12 | `PATCH` (only `lastname`, to Eloria) | State 2 (redacted structure check) |
| 13–14 | `GET` updated | State 2 |
| 15–16 | search firstname + Eloria | booking found exactly once |
| 17–18 | search firstname + Elroia | booking not found |
| Final | `afterUpdate.assertAll()` (line 179) | reports accumulated soft failures if Stages 11–18 complete without a hard failure |

The expected membership sequence at Stages 8, 10, 16 and 18 is 1/0/1/0.
Calculated from the successful code path: 9 logical HTTP calls, 4 booking
response validations, 28 business-field comparisons (4 × 7) and 4
membership comparisons.

### Shared infrastructure changes

`BookingApiSupport` gained the search support while keeping the existing
behavior:

- **`searchBookings(firstname, lastname)`:** unauthenticated
  `GET /booking` with the same request configuration as the other
  requests. REST Assured adds and encodes both query parameters; no query
  string is built by hand.
- **`requireJsonRoot`:** the status, media-type, single body read,
  nonblank-body and parsing checks of `requireJsonObjectResponse` were
  extracted into one private method. `requireJsonObjectResponse` calls it
  and then requires an object root. The order of checks and the messages
  are unchanged, and `requireRedactedJsonObjectResponse` still delegates
  to it. A failure stack trace now contains additional frames.
- **`requireJsonArrayResponse`:** the same common checks, then an array
  root. An HTTP error, an empty body, malformed JSON, JSON null or any
  other root type fails and is never taken as "no results".
- **`countBookingIdOccurrences`:** validates every element and counts the
  target ID. Diagnostics name the element position and the array size,
  never the array contents.
- **`requirePositiveBookingId`:** the existing two-argument method keeps
  its signature and messages and delegates to a new private overload with
  a `hideValue` flag. Only search-result elements use the hidden form.

An independent review correction ensured that a rejected search-result
`bookingid` is never included in a diagnostic message. Search results can
contain arbitrary values written by other clients of the shared service,
so the message reports only the JSON type, followed by "(value not shown)".
Creation responses keep the existing message.

A booking ID must still be a positive JSON integer that fits in a `long`.
The validator accepts `Integer`, `Long`, `BigInteger` and `BigDecimal` with
scale 0. It rejects binary floating-point values. For example,
`new BigDecimal("9.13E2").scale() == 0`, so
such a `BigDecimal` would be accepted as 913. How REST Assured actually
parses alternative numeric spellings in a response was not established.

### Compilation and execution history

| Step | Scope | Result | Maven |
|---|---|---|---:|
| Compilation 1 | Offline `test-compile` of the original | BUILD SUCCESS, 35 test sources, Java target 21 | 9.930 s |
| Compilation 2 | Offline `test-compile` of the experiment | BUILD SUCCESS, 35 test sources, Java target 21 | 10.805 s |

For the experimental compilation, the main class and the three
simulation-related nested class files were verified. The compilations
executed no tests.

| # | Completed (PT, Dec 27) | Scope | Result | TestNG | Surefire | Maven |
|---|---|---|---|---:|---:|---:|
| 1 | 15:50:14 | First live API-006 execution | 1/1 passed | method 1855 ms; suite 1880 ms | testcase 1.855 s; class 2.116 s | 5.965 s |
| 2 | 16:24:46 | Controlled in-memory failure | 1 expected failure | method 194 ms; suite 221 ms | testcase 0.196 s; class 0.463 s | 4.306 s |
| 3 | 16:42:19 | Restored API-006 recovery | 1/1 passed | method 1730 ms; suite 1756 ms | testcase 1.730 s; class 1.979 s | 3.606 s |
| 4 | 16:50:47 | Combined API regression | 6/6 passed | suite 4299 ms | suite 4.537 s | 6.219 s |
| 5 | 17:03:49 | Regular regression | 35/35 passed | suite 109204 ms | suite 109.581 s | 01:50 min |

All test runs had zero errors and zero skipped tests. The Surefire fork IDs
were `15-50-10_150`, `16-24-44_341`, `16-42-16_581`, `16-50-42_074` and
`17-01-59_463` (each prefixed `2026-12-27T` and suffixed `-jvmRun1`).
Completion times, Maven totals and the compilation records are
owner-reported; the TestNG and Surefire figures were verified in the XML
reports.

### Controlled failure experiment

The temporary experimental source had 638 lines. Sixteen marked temporary
block pairs (T1a, T1b and T2–T15) replaced both credential reads and all
nine live call sites. Eleven original lines were kept verbatim in
`// ORIGINAL:` comments for restoration. A private, invocation-local
simulation served nine planned exchanges strictly in order as in-memory
REST Assured `ResponseBuilder` responses (HTTP 200, `application/json;
charset=utf-8`). It used synthetic local credentials, a harmless synthetic
token and the synthetic booking ID 913, and kept the per-invocation run
marker. No real credential was read and no live request path remained.
The response bodies were independent literals, not derived from the
fixtures, request bodies or validators. The original fixtures,
preconditions, validators, expected counts, stage labels, gate,
`SoftAssert` instances and failure aggregation were unchanged.

| Exchange | Simulated operation | Response |
|---|---|---|
| 1 | `POST /auth` | synthetic token |
| 2 | `POST /booking` | ID 913, State 1 booking |
| 3 | baseline `GET` | State 1 |
| 4 | Stage 8 search (Elroia) | IDs [101, 913] |
| 5 | Stage 10 search (Eloria) | IDs [202] |
| 6 | `PATCH` | State 2 |
| 7 | updated `GET` | State 2 |
| 8 | Stage 16 search (Eloria) | IDs [913, 202] |
| 9 | Stage 18 search (Elroia) | IDs **[101, 913]** |

The only injected fault was the retention of booking 913 in the final
old-name search; a healthy response would have contained only 101. The
same injected state left the booking discoverable under both names after
the update. Expected membership was 1/0/1/0; simulated membership was
1/0/1/1.

Temporary safeguards, reported with the prefix "TEMPORARY simulation
safeguard", checked the operation order, booking ID 913 for both GETs and
the PATCH, the synthetic credentials and token, the creation and PATCH
request bodies, the firstname and lastname of all four searches, the
synthetic data and the consumption of every exchange exactly once. The
final consumption check, at experimental line 230, ran before the original
`afterUpdate.assertAll()` so that it was reached despite the expected
Stage 18 soft failure.

Exactly one mismatch was reported, raised by the original
`afterUpdate.assertAll()` at line 232 of the experimental source:

`API-006 [Stage 18 - GET /booking original-name search after update
response]: booking 913 expected 0 occurrences but found 1`

**Direct XML evidence:** one `java.lang.AssertionError` from
`SoftAssert.assertAll` at that line, containing one message, with no
hard-failure wrapper, no cause, no safeguard failure, no configuration
failure, no error and no skipped test. **Code-based inference:** line 232
can only be reached after the baseline gate at experimental line 186
passed, the Stage 11–18 try block completed and the consumption safeguard
passed. All 28 business-field comparisons therefore matched, all seven
search-result elements passed the structural checks and all nine
exchanges were consumed. The XML contains no per-stage trace.

The experiment demonstrated sensitivity to the injected fault; it did not
establish an application defect.

### Restoration and recovery

Before the experiment, Lia independently reconstructed the original source
in memory and verified exact byte equality with the approved source. After
Run 2, all temporary blocks were removed bottom-up with exact-match edits,
and the eleven `// ORIGINAL:` lines were restored with only the prefix
removed. The 638-line experimental source became the 327-line original.
Source inspection confirmed that no temporary import, constant, helper,
nested type, marker or synthetic booking ID remained; that both
environment variable reads and all nine live call sites were restored; and
that the gate and the final assertion were back at lines 148 and 179. The
restored source independently matched the original line count, byte
count, Git blob and SHA-256.

Before the recovery compilation, the four experimental compiled class
files (the main class and three nested simulation classes) were isolated
in `target/api006-experimental-classes-20261227-164152654/`. This is an
isolation directory for experimental binaries, not an XML evidence
archive. The restored main class was freshly compiled, and the three
nested simulation classes were absent from the active test-class
directory.

The sequence was PASS (first live run), EXPECTED FAILURE (controlled
experiment) and PASS (recovery run on the exact original source).

### Combined API regression

Completed at 16:50:47 PT: 6/6 passed, 0 failures, 0 errors, 0 skipped. One
invocation per expected API class ran in one Surefire fork,
`2026-12-27T16-50-42_074-jvmRun1`. TestNG suite 4299 ms; Surefire suite
4.537 s; Maven 6.219 s (owner-reported).

| Scenario | Method | TestNG | Status |
|---|---|---:|---|
| API-001 | `verifyBookingResponseAndDataIntegrity` | 1182 ms | PASS |
| API-002 | `verifyBookingIsolationAndDataIntegrity` | 378 ms | PASS |
| API-003 | `verifyPartialBookingUpdateAndDataIntegrity` | 473 ms | PASS |
| API-004 | `verifyBookingUpdateIsolationAndDataIntegrity` | 767 ms | PASS |
| API-005 | `verifySequentialBookingUpdatesAndDataIntegrity` | 645 ms | PASS |
| API-006 | `verifyBookingSearchConsistencyAfterLastNameUpdate` | 831 ms | PASS |

The method durations add up to 4276 ms, 23 ms below the suite duration.
The SLF4J warning appeared once. If execution was sequential, the
one-second timestamps fit only the order API-001, API-002, API-003,
API-006, API-005, API-004; this order is inferred, not independently
established.

Calculated from the reviewed source, not captured network traffic:

| Figure | API-001 | API-002 | API-003 | API-004 | API-005 | API-006 | Total |
|---|---:|---:|---:|---:|---:|---:|---:|
| Authentication requests | 0 | 0 | 1 | 1 | 1 | 1 | 4 |
| Booking creations | 1 | 2 | 1 | 2 | 1 | 1 | 8 |
| Booking retrievals | 1 | 2 | 2 | 4 | 3 | 2 | 14 |
| Searches | 0 | 0 | 0 | 0 | 0 | 4 | 4 |
| Partial updates | 0 | 0 | 1 | 1 | 2 | 1 | 5 |
| Logical HTTP calls | 2 | 4 | 5 | 8 | 7 | 9 | 35 |
| Booking response validations | 2 | 4 | 4 | 7 | 6 | 4 | 27 |
| Business-field comparisons | 14 | 28 | 28 | 49 | 42 | 28 | 189 |
| Search membership comparisons | 0 | 0 | 0 | 0 | 0 | 4 | 4 |

Search-result element checks depend on the live data and are not counted.
On this path, the common JSON-root check processes 31 object responses (27
booking validations and 4 authentication responses) and 4 array
responses.

| Combined API run | Tests | HTTP calls | Validations | Comparisons | TestNG suite | Surefire suite | Maven |
|---|---:|---:|---:|---:|---:|---:|---:|
| Checkpoint 030 | 5 | 26 | 23 | 161 | 3133 ms | 3.375 s | 5.003 s |
| Checkpoint 031 | 6 | 35 | 27 | 189 | 4299 ms | 4.537 s | 6.219 s |

The run provides compatibility evidence for the shared changes on the
exercised success paths of API-001 through API-005. It does not verify the
failure paths or diagnostics of the extracted and new checks, such as a
non-200 status, an invalid media type, an empty or malformed body, a wrong
root type, a non-object search element or a rejected booking ID.

### Regular regression and isolation

Completed at 17:03:49 PT: 35/35 passed, 0 failures, 0 errors, 0 skipped,
in fork `2026-12-27T17-01-59_463-jvmRun1`. TestNG suite 109204 ms;
Surefire suite 109.581 s; Maven 01:50 min (owner-reported). The scope is
unchanged: 35 invocations across 18 classes (AV-005 ×3, AV-011 ×2, AV-014
×9, AV-015 ×6, `WebFormTest` ×2 and 13 classes ×1), with no duplicate
invocation, no configuration failure and 34 successful browser
setUp/tearDown pairs; `EnvironmentSmokeTest` ran without a browser
lifecycle. No API integration test ran, and neither did AV-009
(`FlightSelectionIntegrityCheck`) nor AV-017 (`CardTypeAccessibilityCheck`);
both keep their existing defect status. The `*IT` and `*Check` names fall
outside the default Surefire inclusion patterns in this project.

The combined and regular runs account for 41 successful invocations in two
separate executions.

### Performance observations

| TestNG level | Checkpoint 030 | Checkpoint 031 | Change |
|---|---:|---:|---:|
| Suite | 69532 ms | 109204 ms | +39672 ms |
| Test methods (35) | 50317 ms | 89017 ms | +38700 ms |
| setUp (34) | 15946 ms | 15901 ms | −45 ms |
| tearDown (34) | 3211 ms | 4233 ms | +1022 ms |
| Unaccounted | 58 ms | 53 ms | −5 ms |

Approximately 97.55% of the suite increase occurred within recorded
test-method durations. The classes ran back to back without a gap at
one-second resolution. The first `BrowserSmokeTest` setUp took 3427 ms
(4285 ms in Checkpoint 030).

The original Checkpoint 030 XML had been overwritten. Lia recovered the
Checkpoint 030 figures below from the saved Checkpoint 030
regular-regression verification report; they are consistent with the
1469–1891 ms range recorded in Checkpoint 030.

| AV-015 case | Checkpoint 030 | Checkpoint 031 |
|---|---:|---:|
| INT-01 | 1474 ms | 8599 ms |
| INT-02 | 1891 ms | 2114 ms |
| INT-03 | 1528 ms | 2256 ms |
| INT-04 | 1577 ms | 2939 ms |
| INT-05 | 1579 ms | 2722 ms |
| INT-06 | 1469 ms | 2290 ms |
| Total | 9518 ms | 20920 ms |

AV-015 took 11402 ms longer, approximately 28.74% of the suite increase.
The Checkpoint 029 slowdown of INT-02 and INT-03 (45549 ms and 24913 ms)
did not recur at its former magnitude.

The three longest current cases were AV-015 INT-01 (8599 ms), AV-014 case
06 (8593 ms) and AV-008 (7678 ms). The saved Checkpoint 030 top-five
ranking ended at 1890 ms, and AV-014 case 06 and AV-008 were outside it,
so their Checkpoint 030 durations were at most 1890 ms. As a calculated
lower bound, the three cases took at least 19616 ms longer, approximately
50.7% of the test-method increase. This bound overlaps the AV-015 figure
through INT-01, so the two figures are not added. No cause has been
established. No timeout or retry evidence was reported, and no
performance settings were changed.

### Evidence preservation

For each of Runs 1–4, the two original XML reports were archived under
`target/` before the next test execution. Each archived copy matched the
SHA-256 of its source.

| Archive | Run (fork) | Reports |
|---|---|---|
| `target/api006-first-live-20261227-155010150/` | first live (`15-50-10_150`) | `testng-results.xml`, API-006 class report |
| `target/api006-controlled-failure-20261227-162444341/` | controlled failure (`16-24-44_341`) | `testng-results.xml`, API-006 class report |
| `target/api006-recovery-20261227-164216581/` | recovery (`16-42-16_581`) | `testng-results.xml`, API-006 class report |
| `target/api-combined-20261227-165042074/` | combined API (`16-50-42_074`) | `testng-results.xml`, `TEST-TestSuite.xml` |

The class report is `TEST-com.eloria.api.BookingSearchConsistencyIT.xml`.
The four archives hold eight XML reports. They are local, under `target/`,
and would be deleted by `mvn clean`. This entry does not record a
separate archive of the regular regression.

In `target/surefire-reports/`, `testng-results.xml` and `TEST-TestSuite.xml`
now belong to the 17:03 regular regression. Individual API class reports
come from earlier single-class runs; the API-006 class report is from
Run 3. Both `testng-failed.xml` files, at the top level and under
`Surefire suite/`, still list only the API-006 test method as failed. That
contradicts the later passing runs, so they are stale, presumably from
Run 2. Rerunning that failed suite would invoke the restored live API-006
test, which reads credentials and sends real HTTP requests.

### Limitations and defect status

- Restful Booker is a shared public demonstration service; other clients
  can create, change or delete records during a run.
- Synthetic bookings are not deleted.
- Each search is assumed to reflect the preceding write immediately;
  eventual consistency is not handled.
- Independent enforcement of the `firstname` filter was not established;
  membership is decided by booking ID.
- Search array sizes depend on the live data and are not checked.
- Network traffic was not independently captured; individual HTTP response
  times were not measured.
- The full TestNG experiment injected one search fault. It did not cover
  absence under the new name, absence under both names, duplicate target
  IDs, baseline search faults or malformed search results. Separate
  isolated helper checks did not exercise the full TestNG path.
- The controlled experiment bypassed real authenticated request handling,
  including the PATCH cookie-safety check and the redacted request-failure
  wrapper.
- The redaction is a design measure for identified sensitive paths, not an
  absolute guarantee.
- This checkpoint omits credentials, tokens, cookie contents, authentication
  payloads and complete request bodies.
- The existing SLF4J no-provider warning and the Chrome CDP 159/158
  compatibility warning remain.
- No new application defect was registered. BD-001 and BD-002 remain open
  and unchanged.

## Checkpoint 032 — December 28, 2026 (Pacific Time)

**CI-001 — GitHub Actions Integration and Controlled Cloud Failure Verification**

**Status:** The project's first GitHub Actions workflow ran
`EnvironmentSmokeTest` three times on a GitHub-hosted Ubuntu 24.04 runner.
The baseline passed. In a controlled experiment, a failure injected on the
runner failed the job as designed. The recovery run passed. Independent XML
verification passed in Runs 1 and 3 and was skipped in Run 2. The branch
`ci/001-smoke` is published; it has not been merged into `main`. No
application defect was established.

### Objective and risk

Until this checkpoint, every execution recorded in this log ran on the
local Windows machine. This leaves two risks:

- **Local-only execution:** a build can depend on the local JDK, Maven
  installation, IDE settings, cached dependencies or files outside Git. It
  can then pass locally and fail anywhere else. Until now, nothing checked
  that the committed content builds from a clean checkout.
- **A successful build without the intended test:** Maven can report
  success when the intended test was not selected, ran no method or was
  skipped. A successful exit code does not by itself prove that the
  intended method executed and passed.

CI-001 addresses the first risk with a clean GitHub-hosted runner. It
addresses the second with an independent check of the XML reports after
Maven finishes.

The scope is deliberately limited to `EnvironmentSmokeTest`
(`verifyBasicCalculation`, which asserts that `2 + 2` equals 4). It needs no
browser, network service or credentials. The Phase 1 read-only readiness
assessment found that no Java or Maven change was necessary.

### Implementation and Git history

| Commit | Parent | Role | Changes |
|---|---|---|---|
| `7ad34156c5cab272654177a3733f77ca83ed2691` | `5c1c8c7f687b6becb5a138ea4cd8bb8b39cc6564` | original implementation (Run 1) | new `.github/workflows/ci-smoke.yml`, 150 insertions |
| `4d61823b9d09812b8e264d6dc6eed5699062a89c` | `7ad3415` | controlled failure (Run 2) | `ci-smoke.yml`: 24 insertions, 0 deletions, 150 → 174 lines |
| `3c9ba158d3a6a8b83f26c17758ff28b1e9b3b168` | `4d61823` | recovery by `git revert` (Run 3) | `ci-smoke.yml`: 24 experimental lines removed, 174 → 150 lines |

The parent `5c1c8c7` is the Checkpoint 031 documentation commit. None of the
three commits changes `pom.xml`, Java sources, `.gitignore` or this log.

| Setting | Value |
|---|---|
| Workflow name | `CI-001 - Environment Smoke Test` |
| Trigger | `push` to `ci/001-smoke` only; no `main`, `pull_request`, `workflow_dispatch` or schedule trigger |
| Permissions | `contents: read` |
| Job | one job, `environment-smoke` |
| Runner | `ubuntu-24.04` |
| Timeout | 10 minutes |
| Checkout | `actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1` (v7.0.1), `persist-credentials: false` |
| Java | `actions/setup-java@d1374f8ac74474200d16ef8ecee22c7ae7a51880` (v6.3.0), `temurin`, `'21'`, no caching |
| Environment check | `java -version` and `mvn -version` only |
| Build | `mvn -B -ntp -Dtest=EnvironmentSmokeTest clean test` |
| Report check | inline Python 3 with the standard-library `xml.etree.ElementTree` |

Both actions are pinned to full commit SHAs, so moving a version tag cannot
change the code that runs; the version comments are for the reader.
Checkout does not keep the token in the runner's Git configuration. Every
`run` step uses `shell: bash`, which stops at the first nonzero exit. The
original workflow has no `continue-on-error`, `if:` conditions, retries,
test-skipping flags, secrets, caches or artifact uploads. A step runs only
when the previous steps succeeded, so the XML check runs only after a
successful Maven build.

Maven itself fails on a compilation error and on a failed test. By
Surefire's default it also fails when the `-Dtest` pattern matches no
class; this default was not separately exercised in CI.

### Independent XML verification

After Maven succeeds, the final step reads `target/surefire-reports/`.
Because the build runs `clean` on a fresh runner, it sees only reports
from the current run.

- **Surefire:** exactly one top-level `TEST-*.xml` (the `junitreports/`
  subfolder is not searched); root element `<testsuite>`; `tests` 1,
  `failures` 0, `errors` 0, `skipped` 0; exactly one `<testcase>`, with
  classname `com.eloria.tests.EnvironmentSmokeTest` and name
  `verifyBasicCalculation`; no `failure`, `error`, `skipped`, rerun or
  flaky child element.
- **TestNG:** `testng-results.xml` exists; root element `<testng-results>`;
  `total` 1, `passed` 1, `failed` 0, `skipped` 0; exactly one
  non-configuration `test-method`, read inside its `<class>` element so
  that the class name is checked; exact class, exact method and status
  `PASS`.

| Risk | Safeguard |
|---|---|
| Missing report | a missing `testng-results.xml`, or no top-level `TEST-*.xml`, fails the step |
| Malformed report | the XML parse error is reported and fails the step |
| Missing or invalid count | each required attribute must be present and an integer |
| Zero execution | `tests` and `total` must be 1, with exactly one test case and one test method |
| Skipped test | `skipped` must be 0 in both reports; no `<skipped>` child; status must be `PASS` |
| Hidden failure | `failures`, `errors` and `failed` must be 0; no `failure`, `error`, rerun or flaky child |
| Wrong method | exact `verifyBasicCalculation` in both reports |
| Wrong class | exact `com.eloria.tests.EnvironmentSmokeTest` in both reports |
| Duplicate execution | exactly one top-level `TEST-*.xml`, one `<testcase>` and one non-configuration test method |

The script uses explicit checks without Python `assert`. If it collects
any errors, it prints the diagnostics and exits with code 1. When both
reports pass, it prints a short success summary.

### Independent pre-publication verification

Before publication, Lia tested the XML verification logic separately with
synthetic reports in an isolated environment. All 33 outcomes were as
expected: 3 valid report sets were accepted and 30 invalid ones were
rejected. These checks ran only the Python logic against constructed XML.
They did not involve Maven, reports from a real Surefire or TestNG run, or
GitHub Actions. The individual cases are not recorded in this entry.

### Cloud execution evidence

All execution evidence below was supplied by Denys through GitHub Actions
logs, screenshots and Git terminal output, and reviewed by Lia. The raw
cloud XML reports were not downloaded.

**Run 1 — Baseline (`7ad3415`).** Temurin 21.0.13.1+2 LTS, Apache Maven
3.10.2, Maven Compiler Plugin 3.16.0 and Surefire 3.5.4. `pom.xml` does not
declare the compiler plugin, so its version came from Maven's defaults.
Maven compiled 35 test source files and ran 1 test: 0 failures, 0 errors,
0 skipped. Maven finished at 06:33:33 PT. XML verification passed, and the
job succeeded.

**Run 2 — Controlled failure (`4d61823`).** The commit inserted one step
between the version check and the Maven build. The step runs only when all
four conditions hold:

- the event is `push`;
- the ref is `refs/heads/ci/001-smoke`;
- `github.event.before` equals
  `7ad34156c5cab272654177a3733f77ca83ed2691`, the previous remote SHA;
- the head commit message starts with `[CI-001-FAIL] `.

The `github.event.before` condition matches only a push whose previous
remote tip is the baseline. Ordinary later pushes do not satisfy it.

The step used inline Python and first required exactly one
`Assert.assertEquals(` and exactly one line that is the original assertion.
Only then did it change the expected value from 4 to 5 in the runner's
working copy and read the file back to confirm the change. The tracked
Java source remained unchanged. The step printed:

```
CI-001: expected value 4 -> 5 verified on runner
```

Maven compiled 35 test source files and ran 1 test: 1 failure, 0 errors,
0 skipped. The failure was:

```
EnvironmentSmokeTest.verifyBasicCalculation:9
expected [5] but found [4]
```

Maven reported BUILD FAILURE at 07:24:02 PT, and the step ended with
process exit code 1. The XML verification step was skipped, and the job
failed as expected.

This was a genuine test failure and a successful controlled experiment:

- The injection step ran and confirmed its edit, so the failure was not
  caused by a skipped or broken injection.
- All 35 test sources compiled and the test executed, which rules out
  compilation and dependency-resolution failures.
- The stack trace shows `java.lang.AssertionError` at
  `EnvironmentSmokeTest.java:9` in `verifyBasicCalculation`.
  The message `expected [5] but found [4]` matches the injected change.
- The run took 23 seconds, far below the 10-minute limit, so it was not a
  timeout. No infrastructure failure was reported.
- The failure propagated from TestNG through Surefire, Maven and bash to
  GitHub Actions: the build failed, the next step was skipped and the job
  failed.

**Run 3 — Recovery (`3c9ba15`).** A Git revert of `4d61823` removed the 24
experimental lines, and the injection step was absent. Maven compiled 35
test source files and ran 1 test: 0 failures, 0 errors, 0 skipped. Maven
finished at 09:52:06 PT. Surefire and TestNG XML verification passed, and
the job succeeded.

| | Run 1 — Baseline | Run 2 — Controlled failure | Run 3 — Recovery |
|---|---|---|---|
| Commit | `7ad3415` | `4d61823` | `3c9ba15` |
| Workflow lines | 150 | 174 | 150 |
| Injection step | absent | ran, 4 → 5 confirmed | absent |
| Maven finished (PT) | 06:33:33 | 07:24:02 | 09:52:06 |
| Test sources compiled | 35 | 35 | 35 |
| Tests / failures / errors / skipped | 1 / 0 / 0 / 0 | 1 / 1 / 0 / 0 | 1 / 0 / 0 / 0 |
| Surefire method | not recorded | 0.020 s | not recorded |
| Surefire class | 0.575 s | 0.592 s | 0.407 s |
| Maven total | 10.566 s | 11.172 s | 9.303 s |
| Maven workflow step | 12 s | 14 s | 11 s |
| GitHub Actions job | 20 s | 23 s | 18 s |
| Maven result | success | BUILD FAILURE, exit code 1 | success |
| XML verification | passed | skipped | passed |
| Job result | SUCCESS | FAILED (expected) | SUCCESS |

Only Run 1 includes full Java and Maven version output in the supplied
logs. All three runs show Maven Compiler Plugin 3.16.0 and Surefire 3.5.4.

### Restoration evidence

The original commit `7ad3415` and the recovery commit `3c9ba15` have the
same Git tree object, `86fa924bdbd677b79be1836305272bf98e6118f1`. A tree
object identifies every tracked file and directory. The whole tracked
project, including all workflow and Java sources, is therefore identical in
both commits. The revert kept history: the experiment commit `4d61823`
stays visible and auditable, and no history was rewritten or force-pushed.
Run 3 passed on exactly the content of Run 1, so the baseline result
reproduced.

Before this entry was written, the local `.github/workflows/ci-smoke.yml`
was inspected: it has 150 lines and no injection step.

### Observations and limitations

- A Maven Compiler warning about the dependency state of `target/classes`
  was observed.
- The existing SLF4J no-provider warning remains.
- Neither warning blocked successful execution.
- No performance improvement is claimed. The timing differences between
  the three runs are not interpreted.
- Only `EnvironmentSmokeTest` ran in CI. The UI and API regression suites
  did not run in CI.
- The workflow uses no dependency caching and uploads no artifacts.
- The raw cloud XML reports were not independently downloaded or archived.
- No repository secrets were introduced.
- No `pom.xml` or Java changes were committed.
- This checkpoint omits credentials, tokens and other secrets.
- No new application defect was established. BD-001 and BD-002 remain open
  and unchanged.

### Publication status

The CI branch `ci/001-smoke` was published. The remote `main` branch was
still at `5c1c8c7` in all three publication audits. No merge into `main`
has been performed.

## Checkpoint 033 — December 29, 2026 (Pacific Time)

**CI-002 — Automated Smoke Test Execution on Pull Request Creation**

**Status:** CI-001 was merged into `main` through PR #1. PR #2 proposes
smoke checks for pull requests targeting `main`. No new run was observed
after the initial push to `ci/002-pull-request`. Opening PR #2
started Workflow Run #5 through the `pull_request` event, and the run
passed. PR #2 remains open. The `synchronize` experiment is pending, and the
`reopened` event has not been exercised. No application defect was
established.

### Previous checkpoint integration

CI-001 was merged through PR #1.

| Item | Value |
|---|---|
| Merge commit | `c00971986f084330273b29fe97b0398cea876468` |
| Shared Git tree (reviewed branch and merge commit) | `58737c59eba82a90d773360571bdc6dcc3016ac1` |

The reviewed branch and the merge commit have the same Git tree object, so
the content merged into `main` is exactly the content that was reviewed.
After synchronization, local `main`, `origin/main` and the remote `main`
branch were verified at the same merge commit.

### Objective and risk

Under CI-001, only pushes to `ci/001-smoke` triggered the smoke workflow.
PR #1 displayed the push check for `ef33a3e`. Opening the PR did not
trigger a separate check of the proposed merge. This left two risks.

- **Integration without CI validation:** a pull request can be reviewed
  and merged without any automatic check that the proposed content builds
  from a clean checkout and that the smoke test executes and passes. The
  outcome then depends on whether someone remembers to run the check
  manually.
- **A stale successful check:** a pull request can receive new commits
  after a successful run. If no new run starts, the visible success belongs
  to an earlier revision and says nothing about the content that would
  actually be merged.

CI-002 addresses the first risk by running the workflow when a pull
request targeting `main` is opened. It is configured to address the second
risk by running again when new commits are pushed to the pull request
branch. Only the first part has been verified experimentally so far.

### Implementation

| Item | Value |
|---|---|
| Branch | `ci/002-pull-request` |
| Implementation commit | `96ac671284ac9605dfc7e6cb22198df2d6c4b239` |
| Parent | `c00971986f084330273b29fe97b0398cea876468` (the PR #1 merge commit) |
| Files changed | `.github/workflows/ci-smoke.yml` only |
| Diff | 4 insertions, 0 deletions |
| Workflow length | 150 → 154 lines |

The trigger section after the change:

```yaml
on:
  push:
    branches:
      - ci/001-smoke
  pull_request:
    branches:
      - main
    types: [opened, synchronize, reopened]
```

Under `pull_request`, `branches: [main]` filters by the target branch.
The source branch name does not affect this filter. Merge conflicts
prevent `pull_request` workflows from running.

| Type | Configured meaning | Experimentally observed |
|---|---|---|
| `opened` | a pull request targeting `main` is created | yes: PR #2, Run #5 |
| `synchronize` | new commits are pushed to the head branch of an open pull request | not yet; pending |
| `reopened` | a closed pull request is reopened | no |

These three types are GitHub's default activity types for `pull_request`.
They are listed explicitly so that the intended behavior is visible in the
workflow file.

The existing CI-001 `push` trigger for `ci/001-smoke` was retained. The
Maven command, the Java configuration, the XML validator, the
`contents: read` permissions and the pinned actions were unchanged. The
workflow name remains `CI-001 - Environment Smoke Test`.

Before this entry was written, the local `.github/workflows/ci-smoke.yml`
was inspected: it has 154 lines and contains the trigger section shown
above.

### Negative scenario — push without a pull request

The initial push of `96ac671` to `ci/002-pull-request` occurred while no
pull request was open for the branch. The branch matches neither the
`push` filter (`ci/001-smoke`) nor, without a pull request, the
`pull_request` trigger.

No new workflow run was observed in GitHub Actions. The workflow history
still contained only the four previous CI-001 runs. The exact length of the
observation period was not recorded.

### Positive scenario — pull request creation

PR #2 was opened from `ci/002-pull-request` targeting `main`. The PR head
remained `96ac671`. GitHub displayed the `pull_request` event for the new
run.

| Evidence | Value |
|---|---|
| Workflow run | #5 |
| Event | `pull_request` |
| GitHub Actions job | 21 s |
| Maven workflow step | 10 s |
| Maven total time | 7.863 s |
| Test class elapsed time | 0.359 s |
| Test sources compiled | 35 |
| Tests / failures / errors / skipped | 1 / 0 / 0 / 0 |
| Maven result | BUILD SUCCESS |
| Maven finished (PT) | 16:03:44, December 29 |
| Surefire XML verification | passed |
| TestNG XML verification | passed |
| Executed test | `EnvironmentSmokeTest.verifyBasicCalculation` — passed |
| Job result | SUCCESS |

**PR head versus temporary merge commit.** The head of PR #2 was
`96ac671` when Run #5 started. For an open, mergeable pull request,
GitHub sets `GITHUB_SHA` to the temporary merge commit. This workflow
uses the default `actions/checkout` ref. For Run #5, the expected ref
was `refs/pull/2/merge`. The evidence reviewed for this entry did not
include the exact SHA checked out by the runner.

The existing Maven Compiler warning about the dependency state of
`target/classes` and the SLF4J no-provider warning appeared again. Neither
blocked successful execution.

### Current status and limitations

- PR #2 remains open; it has not been merged.
- The `opened` trigger was verified by Run #5.
- The `synchronize` experiment is pending. The commit that adds this
  checkpoint is intended to be pushed to `ci/002-pull-request` for that
  experiment. Its result is not part of this entry.
- The `reopened` event has not been exercised.
- No branch protection rule or required status check was verified. A
  failing check is not yet shown to block a merge.
- Only `EnvironmentSmokeTest` ran. The UI and API regression suites were not
  run.
- No `pom.xml` or Java changes were committed.
- No timing differences between runs are interpreted.
- No new application defect was established.

## Checkpoint 034 — December 29, 2026 (Pacific Time)

**CI-002 — Pull Request Trigger Validation, Merge Commit Traceability and Integration Completion**

**Status:** All three configured `pull_request` activity types — `opened`,
`synchronize` and `reopened` — each started a smoke run, and every run
passed. Closing PR #2 without merging started no run. The commit checked
out in Run #7 and the later `refs/pull/2/merge` commit had different SHAs
but the same parents and the same Git tree. PR #2 was merged into `main`
with merge commit `c61eb69`, which has the same tree. The post-merge audit
passed. CI-002 is complete. No CI or application defect was established.

All evidence below was supplied by the QA Lead and independently reviewed
by Lia.

### Continuity

Checkpoint 033 documented the creation of PR #2 and the successful
`opened` run.

| Item | Value |
|---|---|
| Pull request | #2 |
| Source branch | `ci/002-pull-request` |
| Target branch | `main` |
| Implementation commit | `96ac671284ac9605dfc7e6cb22198df2d6c4b239` |
| Checkpoint 033 documentation commit | `fab0bcab17c0c2488242ce46f39c6ddc8d0f6cba` |

### Pull request event validation

| Action | Activity type | Observed result |
|---|---|---|
| Push before PR creation | — | no workflow run observed |
| PR #2 opened | `opened` | Run #5, PASS (documented in Checkpoint 033) |
| Documentation commit `fab0bca` pushed to the open PR | `synchronize` | Run #6, PASS |
| PR #2 closed without merging | — | no additional workflow run observed |
| PR #2 reopened | `reopened` | Run #7, PASS |

Runs #6 and #7 both started automatically. In each run:

- `EnvironmentSmokeTest` passed.
- Maven reported BUILD SUCCESS.
- Maven ran 1 test: 0 failures, 0 errors, 0 skipped.
- Surefire and TestNG XML verification passed.

Every configured activity type was observed starting a run. Run #6 shows
that new commits on an open pull request get a fresh check, so a stale
success from an earlier revision is not left in place. Closing the pull
request is not a configured type, and no run was observed for it. No job
or step durations for Runs #6 and #7 are recorded in this entry.

### Temporary merge commit investigation

**Risk.** A successful CI result must be traceable to the source content
being integrated. If the commit that CI tested cannot be tied to the
content that reaches `main`, the green check does not prove that the
merged content was tested.

**Observation.** The commit checked out during Run #7 differed from the
`refs/pull/2/merge` commit inspected afterwards:

| | Run #7 checkout | Later `refs/pull/2/merge` |
|---|---|---|
| Commit SHA | `60cd1299d1782f3ba4d92a4620d790d0f26aabd9` | `703d4d3333b3df570a8022d2fabc8afbddd60103` |
| Commit date | 2026-12-30T00:54:34Z | 2026-12-29T17:13:16-08:00 |
| First parent | `c00971986f084330273b29fe97b0398cea876468` | `c00971986f084330273b29fe97b0398cea876468` |
| Second parent | `fab0bcab17c0c2488242ce46f39c6ddc8d0f6cba` | `fab0bcab17c0c2488242ce46f39c6ddc8d0f6cba` |
| Git tree | `087e95a802d6fe737c03a32df7c59dc723b4130b` | `087e95a802d6fe737c03a32df7c59dc723b4130b` |

Both commit objects were fetched and inspected. They have the same
parents in the same order and the same Git tree. The commit dates differ
by 18 minutes and 42 seconds (00:54:34 and 01:13:16 UTC).

**Interpretation.** A commit SHA is computed over the whole commit object:
the tree, the ordered parents, the author and committer metadata,
including timestamps, and the message. Two commits with the same tree and
parents can therefore have different SHAs. The timestamp difference
accounts for at least part of the SHA difference. This investigation did
not establish whether it was the only metadata difference. It also did not
establish how or why GitHub regenerated the temporary merge commit.

The identical tree confirms that Run #7 tested exactly the tracked project
content held by the later merge reference. No CI defect or application
defect was established by this discrepancy.

### Pull request merge

GitHub confirmed that all checks had passed and that the branch had no
conflicts with the base branch. PR #2 was merged into `main` with a merge
commit. It integrated the two source commits `96ac671` and `fab0bca`.

| Item | Value |
|---|---|
| Merge commit | `c61eb698b855b167897d238aed4992bc9b85ff2b` |
| First parent | `c00971986f084330273b29fe97b0398cea876468` |
| Second parent | `fab0bcab17c0c2488242ce46f39c6ddc8d0f6cba` |
| Git tree | `087e95a802d6fe737c03a32df7c59dc723b4130b` |

| Commit | Role | SHA | Ordered parents | Tree |
|---|---|---|---|---|
| Run #7 checkout | content tested by Run #7 | `60cd129` | `c009719`, `fab0bca` | `087e95a` |
| `refs/pull/2/merge` | later temporary merge reference | `703d4d3` | `c009719`, `fab0bca` | `087e95a` |
| Actual merge | commit now on `main` | `c61eb69` | `c009719`, `fab0bca` | `087e95a` |

All three commits have different SHAs and the identical Git tree. The
tracked content tested by Run #7 is therefore exactly the tracked content
integrated into `main`.

### Post-merge verification

Local `main` was updated by a fast-forward-only update.

| Item | Value |
|---|---|
| Previous `main` | `c00971986f084330273b29fe97b0398cea876468` |
| Local `main` at verification | `c61eb698b855b167897d238aed4992bc9b85ff2b` |
| Remote `main` at verification | `c61eb698b855b167897d238aed4992bc9b85ff2b` |

| File | Change |
|---|---|
| `.github/workflows/ci-smoke.yml` | 4 insertions |
| `ENGINEERING_LOG.md` | 155 insertions |
| Total | 2 files changed, 159 insertions |

These figures match Checkpoint 033: the workflow grew from 150 to 154
lines, and Checkpoint 033 itself added 155 lines to this log. The working
tree was clean, the local and remote `main` SHAs matched, and the
post-merge audit passed.

### Engineering conclusions and limitations

- CI-002 implementation and validation are complete.
- Automatic smoke testing was demonstrated for the `opened`,
  `synchronize` and `reopened` pull request events.
- The tracked source content tested in CI matched the tracked source
  content integrated into `main`.
- Commit SHA equality and tree equality answer different verification
  questions. Equal SHAs identify the same commit, including its metadata.
  Equal trees identify the same tracked content.
- No production deployment was performed.
- No deployment artifact identity was verified.
- Only `EnvironmentSmokeTest` ran in CI. No full UI or API regression was
  executed in CI.
- Branch protection enforcement was not evaluated.
- No new application defect was established. BD-001 and BD-002 remain open
  and unchanged.

## Checkpoint 035 — December 31, 2026 (Pacific Time)

**CI-003 — Automated Smoke Test Summary, Execution Traceability and Controlled Failure Validation**

**Status:** The smoke workflow now writes a GitHub Actions job summary. It
records execution metadata, the checked-out repository state, step outcomes
and the independently verified XML counts, and it reports a single smoke
verification verdict. Five GitHub Actions runs on PR #3 were documented: a
baseline, two controlled failure experiments and two recoveries. Both
experiments behaved as designed, and both recoveries restored the approved
workflow and the implementation tree. PR #3 remains open; nothing has been
integrated into `main`. No application defect was established.

All GitHub Actions and Git evidence below was supplied by the QA Lead and
reviewed by Lia.

### Objective and motivation

Checkpoint 034 found that the commit checked out in Run #7 and the later
`refs/pull/2/merge` commit had different SHAs but the same parents and the
same tree. The checkout SHA of Run #7 was available in the checkout log.
Its tree and ordered parents, however, were established only afterwards,
by fetching and inspecting the Git objects. The previous workflow had no
consolidated, structured summary of this evidence. The green check showed
that the smoke test passed, but the content it ran on had to be
reconstructed by hand.

CI-003 adds such a summary to the workflow run. It is written whenever the
summary step runs. That step is guarded by `!cancelled()`, so reporting is
not guaranteed for cancelled runs. Individual Git metadata values can also
be `Unavailable`. The objective is to improve CI observability, make each
result traceable to the content actually checked out, and make the
reported smoke result reliable: the summary must never report success
without complete supporting evidence.

### Implementation

| Item | Value |
|---|---|
| Branch | `ci/003-smoke-summary` |
| Pull request | #3, targeting `main` |
| Previous `main` | `e425e20c12c762e50a3edccbb92fc827bc3b871f` |
| Implementation commit | `e68b96d3fcee85dcfff315839e626176efc53f5f` |
| Approved workflow blob | `75f7acdd555ef7522e68e78250945688efa1e165` |
| Implementation tree | `1d459702d5e42e2f0d4eba9457e1537429c95da6` |
| Files changed | `.github/workflows/ci-smoke.yml` only |
| Diff | 302 insertions, 3 deletions |
| Workflow length | 154 → 453 lines |

**Step IDs.** The existing steps received the IDs `checkout`,
`setup-java`, `versions`, `maven` and `xml-verify`, so that later steps can
read their outcomes.

**Structured XML verifier outputs.** The existing verifier still parses
each report once. It now also records every count it parsed successfully.
After all checks, and before either exit path, it writes fixed keys to
`GITHUB_OUTPUT`:

- Surefire: `surefire_tests`, `surefire_failures`, `surefire_errors`,
  `surefire_skipped`;
- TestNG: `testng_total`, `testng_passed`, `testng_failed`,
  `testng_skipped`;
- `verification` (`passed` or `failed`) and `error_count`.

A count is written only if it was present and parsed as an integer. Every
line must match `key=integer` or `key=passed|failed`, so no value can span
lines or add keys. No diagnostic text or XML content is written. The three
deletions in the diff are the `expect_counts` signature and its two calls,
which now pass a report prefix. All existing checks and exit codes are
unchanged.

**Summary step.** A final step, `Write CI summary`, runs under
`if: ${{ !cancelled() }}` with a 2-minute timeout and no
`continue-on-error`. Every GitHub expression is passed in through `env:`;
the inline Python 3 script, which uses only the standard library, contains
no `${{ }}`. Every dynamic value is checked against a strict pattern
before it is displayed; anything else is shown as `Unavailable`. It writes
to `GITHUB_STEP_SUMMARY`:

| Section | Content |
|---|---|
| Execution metadata | run number and attempt; event and activity type; PR number; source commit (PR head SHA, or the pushed SHA for `push`); PR base commit; `GITHUB_SHA` |
| Repository state | HEAD; whether HEAD matches `GITHUB_SHA`; HEAD tree; ordered parents; number of tracked files differing from HEAD; Java version |
| Step outcomes | checkout, JDK setup, version check, Maven, XML verification |
| Test result | expected test, test execution result; when XML verification ran: its output, validation error count and a table of expected versus observed values for all eight counts |

Values that do not apply to the event, such as PR fields on a `push`, are
shown as `Not applicable`.

- **Repository state** is read by the summary step at report time and is
  labeled that way:
  - HEAD and its tree come from `git rev-parse`.
  - `git cat-file -p HEAD` returns the complete commit object. The script
    extracts the parent SHA values from the commit headers, before the
    first blank line. Author information and the commit message are not
    included in the published summary. Any number of parents is supported.
  - `git status --porcelain=v1 --untracked-files=no` reports tracked
    changes in the index and the working tree. The script counts its
    status entries at report time. Only the number is shown, never file
    names.
  - The summary states that the tree is the committed content of HEAD and
    does not include uncommitted runner changes. It also states that
    matching parents establish ancestry only.
- **Java version** is taken only from the setup-java `version` output, and
  only if that step succeeded.
- **Git availability:** Git is queried only after a successful checkout. A
  missing Git, a timeout or a nonzero Git exit code gives `Unavailable`;
  other errors are not suppressed.

**Verdicts.**

PASSED and FAILED require checkout, JDK setup and the version check to
succeed. Any unhandled combination of outcomes yields INCONSISTENT.

| Verdict | Condition | Script exit |
|---|---|---|
| PASSED | Maven and XML verification succeeded; the verification output is `passed`; `error_count` is 0; all eight expected counts are present and correct | 0 |
| FAILED | Maven succeeded and XML verification failed, unless the verification output explicitly reports `passed`; or Maven failed and XML verification was skipped | 0 |
| INCONSISTENT | Maven and XML verification succeeded, but the required verifier outputs are incomplete or inconsistent; or Maven succeeded and XML verification failed, but the verification output reports `passed`; or any otherwise unhandled combination of step outcomes | 1, after the summary is written and the `::error` annotation command is emitted |
| NOT RUN | a setup step failed, and both Maven and XML verification were skipped | 0 |

Missing Git metadata alone does not prevent a PASSED verdict. HEAD, the
tree, the parents and the tracked-file count are reported, but they are
not verdict conditions.

- **Missing evidence** is never replaced with zero. A missing count is
  shown as `Unavailable`, and its row is `Not verified`. Counts are marked
  `Verified` only under a PASSED verdict.
- **When XML verification did not run,** no count table is shown. The
  summary states whether the step was skipped, cancelled, or had no
  recognizable outcome.
- **A Maven failure** is not described as an assertion failure. The summary
  states that it may be a compilation, dependency or test failure, and that
  the Maven log identifies which.
- **After earlier failures,** the summary still runs unless the run was
  cancelled. A FAILED or NOT RUN verdict exits 0 and never masks the
  earlier failure: the failed step keeps the job failed. An INCONSISTENT
  verdict fails the summary step itself, after the summary has been
  written. So when Maven and XML verification both succeed, incomplete or
  inconsistent smoke verification evidence cannot leave a green job. A
  genuine error in the script also fails the step.

**Review history.** Lia conducted an independent offline review of the
implementation before the implementation commit. The results below come
from Lia's contemporaneous review records.

| Review | Workflow | Results |
|---|---|---|
| Initial review | 447 lines | 59 synthetic XML report sets: 3 valid sets accepted, 56 invalid sets rejected; zero acceptance or rejection discrepancies between the original and the extended XML verifier. 93 local summary scenarios. |
| Review of the corrected implementation | 453 lines | 59/59 XML regression cases passed; 93/93 summary scenarios passed. |

The initial review found an exit-code issue. When otherwise successful
steps supplied incomplete evidence, the summary reported INCONSISTENT but
exited 0, which would have left the job green. Three corrections followed:

- an INCONSISTENT verdict now produces an error annotation and exits with
  code 1, after the summary has been written;
- Git unavailability and timeouts are handled and reported as
  `Unavailable`;
- skipped, cancelled and unavailable XML outcomes now produce distinct
  diagnostic messages.

These review figures are reported as recorded per review. They are not
added together, because the scenarios may overlap. The later 17 synthetic
evidence-consistency checks are documented separately below.

**Unchanged scope.** These are unchanged:

- the workflow name, triggers (`push` to `ci/001-smoke`; `pull_request` to
  `main` for `opened`, `synchronize` and `reopened`) and `contents: read`;
- the pinned action SHAs, the runner and the 10-minute job timeout;
- the Maven command `mvn -B -ntp -Dtest=EnvironmentSmokeTest clean test`;
- every XML validation requirement, and the verifier's condition that it
  runs only after Maven succeeds;
- `EnvironmentSmokeTest` (`verifyBasicCalculation`, which asserts
  `2 + 2` equals 4), the other Java sources and `pom.xml`.

### Run #8 — Baseline

| Evidence | Value |
|---|---|
| Event | `pull_request` / `opened` |
| Pull request | #3 |
| Source commit | `e68b96d` |
| HEAD matches `GITHUB_SHA` | yes |
| HEAD tree | the implementation tree `1d45970` |
| Tracked files differing from HEAD | 0 |
| Java version | `21.0.13+2` (setup-java output) |
| Maven / XML verification | SUCCESS / SUCCESS |
| Test execution result | PASSED |
| Validation errors | 0 |
| XML counts | all eight verified |
| GitHub Actions job | SUCCESS |

### Experiment 1 — Malformed TestNG XML report

| Item | Value |
|---|---|
| Experiment commit | `ba07fa9af218af725f981a7a3f4ee4c17f0af766` |
| Temporary workflow change | 55 insertions |
| Run | #9, `pull_request` / `synchronize` |

A temporary step ran only on the runner, after Maven succeeded. It was
gated to `synchronize` events on PR #3 from `ci/003-smoke-summary` to
`main` in this repository. It first confirmed that
`target/surefire-reports/testng-results.xml` existed, was nonempty, parsed
successfully and had the root `<testng-results>`. It then appended one
byte, the character `<`, and confirmed that the report no longer parsed.

The injection step and the independent XML verifier reported the same
parse error:

```
unclosed token: line 18, column 0
```

| Evidence | Value |
|---|---|
| Maven | SUCCESS |
| XML verification | FAILURE |
| XML verification output | `failed` |
| Validation errors | 1 |
| Test execution result | NOT VERIFIED |
| Surefire counts | available: 1 / 0 / 0 / 0 |
| TestNG counts | Unavailable |
| Count rows | all eight `Not verified` |
| HEAD matches `GITHUB_SHA` | yes |
| HEAD tree | `0619097de2d58a2bc4be27f00f4fa9c4f308c35f` |
| Tracked files differing from HEAD | 0 |
| GitHub Actions job | FAILED (expected) |

The HEAD tree differs from the implementation tree. That is expected,
because the experiment commit adds the temporary workflow step.

The XML verifier wrote its structured outputs and then exited with code 1.
In this run, those outputs reached the summary step: the `failed` result,
the error count and the Surefire counts were all displayed. The design
does not depend on this, because a failure verdict never requires the
outputs to be present; this run shows that they were available. Tracked
differences stayed 0 because only the generated report under `target/`
changed, and it is not a tracked file.

**Experiment QA verdict:** PASS.

### Experiment 1 recovery

| Item | Value |
|---|---|
| Recovery commit | `793e0238162140b4aa0a4070763b8a8b2291f052` |
| Method | `git revert` of `ba07fa9`; the 55 temporary lines were removed |
| Restored workflow blob | `75f7acdd555ef7522e68e78250945688efa1e165` |
| Restored Git tree | `1d459702d5e42e2f0d4eba9457e1537429c95da6` |
| Run | #10, `pull_request` / `synchronize` |

The PowerShell recovery audit for this recovery explicitly confirmed the
restored workflow blob. The restored tree was verified directly during the
same recovery.

| Evidence | Value |
|---|---|
| Maven | BUILD SUCCESS; 1 test, 0 failures, 0 errors, 0 skipped |
| XML verification | PASSED |
| XML verification output | `passed` |
| Validation errors | 0 |
| Test execution result | PASSED |
| XML counts | all eight verified |
| HEAD matches `GITHUB_SHA` | yes |
| HEAD tree | the implementation tree |
| Tracked files differing from HEAD | 0 |
| GitHub Actions job | SUCCESS |

### Experiment 2 — Maven assertion failure

| Item | Value |
|---|---|
| Experiment commit | `fede0aabcb408dbcdfd385db208c90d1768a1f40` |
| Temporary workflow change | 65 insertions |
| Run | #11, `pull_request` / `synchronize` |

A temporary step ran only on the runner, after the version check and
before Maven, with the same gating as Experiment 1. It changed
`EnvironmentSmokeTest.java` on the runner as a byte-level edit:

```
Assert.assertEquals(2 + 2, 4);   ->   Assert.assertEquals(2 + 2, 5);
```

It confirmed exactly one replacement and exactly one changed byte, at
offset 214. The file stayed 226 bytes long. The modified file was
deliberately not restored. The tracked Java source in Git was never
changed.

Maven evidence:

```
EnvironmentSmokeTest.verifyBasicCalculation
EnvironmentSmokeTest.java:9
java.lang.AssertionError: expected [5] but found [4]

Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

Maven's total time was 9.347 seconds, and the step ended with exit code 1.

| Summary evidence | Value |
|---|---|
| Maven | FAILURE |
| XML verification | SKIPPED |
| Test execution result | NOT VERIFIED |
| XML count table | not shown |
| Tracked files differing from HEAD | 1 |
| HEAD matches `GITHUB_SHA` | yes |
| HEAD tree | `87618a67ba969c4427ca1b80f23bb60e71cc990f` |
| GitHub Actions job | FAILED (expected) |

**Maven-confirmed failure versus NOT VERIFIED.** The Maven log proves that
the assertion failed. The summary's test result means something narrower:
whether the result was confirmed by the independent XML verification.
Because Maven failed, that verification was skipped, as designed. The
summary therefore does not re-state the failure from its own evidence. It
reports the Maven step as FAILURE and the test result as NOT VERIFIED, and
it points to the Maven log for the cause. It does not call the Maven
failure an assertion failure, because the same outcome could come from a
compilation or dependency failure.

**Why the runner change was visible without changing the commit.** HEAD,
its tree and its parents describe the committed content that was checked
out. Editing a file on the runner changes the working tree, not the
commit, so HEAD still matched `GITHUB_SHA`. The reported HEAD tree,
`87618a6`, is the committed tree. It differs from the implementation tree
because the experiment commit adds the temporary workflow step, and it
cannot reflect the runner's later edit to the Java file. `git status`
compares the working tree with HEAD, so it found the one modified tracked
file. This is the distinction between committed tree identity and
uncommitted runner modifications that the summary states.

**Experiment QA verdict:** PASS.

### Experiment 2 recovery

| Item | Value |
|---|---|
| Recovery commit | `d8e39c54b3ff99b8ba67082d844b7d3450a807c6` |
| Method | `git revert` of `fede0aa`; the 65 temporary lines were removed |
| Restored workflow blob | `75f7acdd555ef7522e68e78250945688efa1e165` |
| Restored Git tree | `1d459702d5e42e2f0d4eba9457e1537429c95da6` |
| Workflow length | 453 lines |
| Run | #12, `pull_request` / `synchronize` |

| Evidence | Value |
|---|---|
| Source commit | `d8e39c5` |
| HEAD matches `GITHUB_SHA` | yes |
| HEAD tree | the implementation tree |
| Tracked files differing from HEAD | 0 |
| Maven / XML verification | SUCCESS / SUCCESS |
| Test execution result | PASSED |
| Validation errors | 0 |
| XML counts | all eight verified |
| GitHub Actions job | SUCCESS |

Before this entry was written, the local `.github/workflows/ci-smoke.yml`
was inspected: it has 453 lines and no temporary experiment block.

### Additional independent offline validation

Lia ran the approved summary script separately against 17 synthetic input
combinations in an isolated environment. In every case, both the Maven
and XML verification outcomes were set to `success`.

| Cases | Input | Result |
|---|---|---|
| 1 | complete and correct evidence | PASSED, exit 0 |
| 8 | one different XML count omitted in each | INCONSISTENT, exit 1 |
| 8 | one different XML count changed to an incorrect value in each | INCONSISTENT, exit 1 |

All 17 cases behaved as expected. In each of the 16 negative cases:

- the summary was written;
- the test result was NOT VERIFIED;
- every count row was `Not verified`;
- an error annotation command was emitted;
- the script exited with code 1.

These were synthetic offline checks of the summary script alone, run with
constructed inputs. They were not GitHub Actions runs, and they did not
involve Maven, real reports or a real job result.

### Comparative results

| | Run #8 | Run #9 | Run #10 | Run #11 | Run #12 |
|---|---|---|---|---|---|
| Role | baseline | Experiment 1 | recovery 1 | Experiment 2 | recovery 2 |
| Activity type | `opened` | `synchronize` | `synchronize` | `synchronize` | `synchronize` |
| Commit | `e68b96d` | `ba07fa9` | `793e023` | `fede0aa` | `d8e39c5` |
| Workflow change | implementation | +55 | −55 (revert) | +65 | −65 (revert) |
| Injection | none | `<` appended to TestNG XML | none | 4 → 5 in test source | none |
| Maven | SUCCESS | SUCCESS | SUCCESS | FAILURE | SUCCESS |
| XML verification | SUCCESS | FAILURE | SUCCESS | SKIPPED | SUCCESS |
| Test execution result | PASSED | NOT VERIFIED | PASSED | NOT VERIFIED | PASSED |
| Validation errors | 0 | 1 | 0 | not shown (XML skipped) | 0 |
| XML counts | 8 verified | Surefire available, TestNG Unavailable; none verified | 8 verified | no table | 8 verified |
| Tracked files differing | 0 | 0 | 0 | 1 | 0 |
| HEAD matches `GITHUB_SHA` | yes | yes | yes | yes | yes |
| HEAD tree | `1d45970` (implementation) | `0619097` | `1d45970` (implementation) | `87618a6` | `1d45970` (implementation) |
| GitHub Actions job | SUCCESS | FAILED | SUCCESS | FAILED | SUCCESS |
| Experiment QA verdict | — | PASS | — | PASS | — |

**CI job status versus experiment QA verdict.** The job status answers
whether the smoke verification passed on that run's content. The QA
verdict answers whether an experiment behaved as designed. In Runs #9 and
#11, the failed job was the expected and correct outcome, so each
experiment passed. A green job in either run would have been an
experiment failure, because it would have meant the injected fault went
undetected.

**Repeated restoration.** Each experiment was removed with `git revert`,
which keeps the history: `ba07fa9` and `fede0aa` stay visible and
auditable. No history was rewritten or force-pushed. Each experiment
commit had its own tree (`0619097` and `87618a6`). Each recovery restored
the approved workflow blob `75f7acd` and the implementation tree
`1d45970`: first in `793e023`, where the PowerShell recovery audit
confirmed the blob, and again in `d8e39c5`. The runs on the recovery
commits, #10 and #12, reported HEAD trees matching the implementation tree
and passed. The baseline result was therefore reproduced twice on
identical tracked content.

### Conclusions and limitations

- The CI-003 implementation and its planned failure and recovery
  validation completed successfully.
- PR #3 is still open at the time of this checkpoint. Nothing has been
  integrated into `main`.
- Both temporary experiment blocks were removed.
- Tracked-file diagnostics are point-in-time observations, made when the
  summary step runs. They do not establish artifact identity, and they do
  not prove the exact working-directory state throughout execution.
- Cancellation and the NOT RUN verdict were not exercised in the five
  documented GitHub Actions runs.
- The INCONSISTENT verdict was tested only offline, with synthetic inputs.
- No production deployment was performed.
- Only `EnvironmentSmokeTest` ran in CI. No full UI or API regression was
  executed in CI.
- Branch protection enforcement was not evaluated.
- No new application defect was established. BD-001 and BD-002 remain open
  and unchanged.
