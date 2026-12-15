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
