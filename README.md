# Eloria · Flight search and booking API tests

**Java 21** · Selenium WebDriver · TestNG · REST Assured · Maven · GitHub Actions

Does a passenger see the flight they selected? After a name correction, can you find the booking under the new name? The tests follow flight selections through **BlazeDemo** and check booking updates in **Restful Booker**, a separate demo API.

| Local regression | Booking API | CI scope | Reproduced defects | Engineering log |
|:---:|:---:|:---:|:---:|:---:|
| **35/35** passed | **6/6** passed | [**1** smoke test](.github/workflows/ci-smoke.yml) | [**2** reports](https://github.com/DanZas13/eloria-test-automation/tree/main/docs/defects) | [**35** checkpoints](ENGINEERING_LOG.md) |

[December 2026 results](ENGINEERING_LOG.md#checkpoint-031--december-27-2026-pacific-time) · [Run the tests](#run-the-tests) · [Browse the code](https://github.com/DanZas13/eloria-test-automation/tree/main/src/test/java/com/eloria) · [Inspect CI runs](https://github.com/DanZas13/eloria-test-automation/actions)

## Two flights, one wrong purchase summary

Both selections on the Boston → London route opened the expected page. A URL check alone would have passed both times.

| Selected in search results | Outbound HTTP POST | Shown on the purchase page |
|---|---|---|
| Virgin America 43 · USD 472.56 | Matched selection | **United UA954 · USD 400** |
| Aer Lingus 9696 · USD 200.98 | Matched selection | **United UA954 · USD 400** |

The [UI check](src/test/java/com/eloria/tests/FlightSelectionIntegrityCheck.java) reproduced the mismatch. In separate runs, a [network test](src/test/java/com/eloria/tests/FlightSelectionRequestIntegrityTest.java) used the Chrome DevTools Protocol to verify the route, airline, flight number and price sent by the browser. The request matched the selected row in both cases. The server-side cause remains unknown.

[Read the flight mismatch report →](docs/defects/BD-001-flight-selection-data-mismatch.md)

## What else could go wrong?

| Risk | How the test checks it |
|---|---|
| A passenger name changes silently | [Six Unicode cases](src/test/java/com/eloria/tests/InternationalPassengerNameTest.java) compare the exact text in the browser, including combining accents, apostrophes, Cyrillic and Chinese characters. |
| A working dropdown has no accessible name | [The accessibility investigation](docs/defects/BD-002-card-type-label-association.md) found that the Card Type label points to `creditCardType` while the control uses `cardType`. Selenium returned an empty accessible name. |
| A booking still appears under the old name | [The search test](src/test/java/com/eloria/api/BookingSearchConsistencyIT.java) updates the surname, retrieves the booking by ID and checks that the ID appears exactly once under the new name and disappears from the old search. |
| An update affects another booking | [The isolation test](src/test/java/com/eloria/api/BookingUpdateIsolationIT.java) changes one record and reads both back to check that the second stays intact. |

The [page objects](https://github.com/DanZas13/eloria-test-automation/tree/main/src/test/java/com/eloria/pages) handle browser interactions. TestNG tests define the expected results and compare them with the page, request or API response.

## How CI earns a green check

The [GitHub Actions workflow](.github/workflows/ci-smoke.yml) runs **one environment smoke test** when a pull request targeting `main` opens, receives new commits or reopens. A Python step checks the test identity and counts in both Surefire and TestNG XML. The summary records the source commit, checked-out commit, Git tree, parents and step outcomes.

[Pull request #3](https://github.com/DanZas13/eloria-test-automation/pull/3) shows two controlled failures and their recoveries.

| Experiment | What happened | Recovery |
|---|---|---|
| Corrupt the TestNG report after Maven succeeds | Run #9 failed XML verification | #10 passed |
| Change the expected result from 4 to 5 on the runner | Run #11 failed the assertion and skipped XML verification | #12 passed |

The final run (#13) passed. Its Git tree matched the [merge into main](https://github.com/DanZas13/eloria-test-automation/commit/332555bd74cd4f9d90d1994858ecc42035c7c34c).

## Run the tests

Use JDK 21 and Maven from the repository root. Browser tests need Chrome and a graphical desktop. The browser and API suites use public demo services.

```sh
# Environment smoke test without a browser
mvn -Dtest=EnvironmentSmokeTest clean test

# Default regression with Chrome
mvn clean test
```

In December 2026, all 35 invocations across 18 classes passed in the default suite. These included 34 browser runs and one smoke test. All six API tests passed in a separate local run. The two known-defect checks run only when selected explicitly.

<details>
<summary><strong>Run the booking API tests</strong></summary>

The [API suite](https://github.com/DanZas13/eloria-test-automation/tree/main/src/test/java/com/eloria/api) writes synthetic bookings to Restful Booker. For authenticated updates, set `RESTFUL_BOOKER_USERNAME` and `RESTFUL_BOOKER_PASSWORD` in your local environment using the demo service credentials.

```sh
# Create and retrieve a booking without credentials
mvn -Dtest=BookingIntegrityIT clean test

# All six API tests, including authenticated updates
mvn "-Dtest=Booking*IT" clean test
```

</details>

<details>
<summary><strong>Reproduce the two known defects</strong></summary>

These checks fail while the documented defects remain reproducible. Run them separately to inspect the assertion messages.

```sh
mvn -Dtest=FlightSelectionIntegrityCheck clean test
mvn -Dtest=CardTypeAccessibilityCheck clean test
```

</details>

Maven writes XML reports to `target/surefire-reports/`. Save any reports you need before the next `clean` run.

---

**Denys Zaslavskiy** · Independent QA project. I designed the scenarios, defined expected results and investigated failures. I used AI tools to help implement the tests and reviewed the changes against browser requests, API responses and test reports.
