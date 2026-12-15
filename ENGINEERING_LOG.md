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
