# BD-002 — Card Type dropdown has an empty accessible name and is not associated with its visible label

| Property | Value |
|---|---|
| ID | BD-002 |
| Application | [BlazeDemo](https://blazedemo.com/) |
| Component | Purchase page, Card Type dropdown |
| Category | Accessibility |
| Status | Open |
| Proposed severity | Major |
| Proposed priority | P2 |
| Root cause | `for`/`id` mismatch observed; see Technical analysis |
| Related automation | AV-017 — [`CardTypeAccessibilityCheck`](../../src/test/java/com/eloria/tests/CardTypeAccessibilityCheck.java) |

## Summary

On the purchase page, the Card Type dropdown has an empty computed
accessible name, and its visible "Card Type" label is not
programmatically associated with it. The label's `for` attribute
references `creditCardType`, while the dropdown's `id` is `cardType`.
Both findings were confirmed by one automated diagnostic run in Chrome.

## Steps to reproduce

1. Open [BlazeDemo](https://blazedemo.com/) in Chrome.
2. Select Boston as the departure and London as the destination.
   Submit **Find Flights**.
3. Select the first available flight with a unique flight number.
   Click **Choose This Flight** in that row.
4. On the purchase page, inspect the Card Type dropdown and its visible
   "Card Type" label: the label's `for` attribute, the dropdown's `id`,
   the dropdown's computed accessible name, and the label's `control`.
5. Stop at the purchase page. Do not enter payment information and do
   not click **Purchase Flight**.

## Expected result

The dropdown has an appropriate accessible name containing its visible
label, Card Type, and the visible HTML label is correctly associated
with the dropdown. The current laboratory automation expects the exact
accessible name `Card Type` and `label.control` to be the dropdown.

## Actual result and evidence

| Property | Observed value |
|---|---|
| Visible label caption | `Card Type` |
| Label `for` attribute | `creditCardType` |
| Dropdown `id` | `cardType` |
| Computed accessible name | empty string |
| `label.control` equals the dropdown | `false` |

All structural preconditions passed before the accessibility checks:
the purchase form was displayed; exactly one `cardType` element existed,
inside the purchase form, as a visible `select`; and exactly one visible
label had the normalized caption "Card Type".

### Automated evidence

- Check: `CardTypeAccessibilityCheck.verifyCardTypeAccessibility()`.
- Maven configuration: `test -Dtest=CardTypeAccessibilityCheck`.
- Run: December 23, 2026; suite 17:39:37–17:39:42 PT.
- Result: one invocation, one `AssertionError` raised by
  `SoftAssert.assertAll()` (`CardTypeAccessibilityCheck.java:68`),
  containing two independent soft-assertion failures:
  - Accessible name: expected `'Card Type'`, found `<empty>`.
  - Label association: expected `label.control` to be the dropdown
    (`true`), found `false`.
- Zero errors and zero skipped tests. Browser setUp and tearDown passed.

| Measure | Source | Value |
|---|---|---:|
| setUp | `testng-results.xml`, `setUp` `duration-ms` | 2.037 s |
| Test method | `testng-results.xml`, test-method `duration-ms` | 2.711 s |
| tearDown | `testng-results.xml`, `tearDown` `duration-ms` | 0.222 s |
| TestNG suite | `testng-results.xml`, `<suite>` `duration-ms` | 5.006 s |
| Surefire test case | `TEST-com.eloria.tests.CardTypeAccessibilityCheck.xml`, `<testcase>` `time` | 2.713 s |
| Surefire test suite | `TEST-com.eloria.tests.CardTypeAccessibilityCheck.xml`, `<testsuite>` `time` | 5.277 s |
| TestNG JUnit-style class | `junitreports/TEST-com.eloria.tests.CardTypeAccessibilityCheck.xml`, `<testsuite>` `time` | 4.970 s |

The 4.970 s figure equals the calculated lifecycle
(2.037 + 2.711 + 0.222 = 4.970 s). The Surefire `<testcase>` time covers
the test method only; the Surefire `<testsuite>` time covers the whole
class run. The Maven total time of 7.718 s is owner-reported.

## Technical analysis

The HTML `for` attribute associates a label with the labelable element
whose `id` matches its value. The visible label references
`creditCardType`, but the dropdown's `id` is `cardType`, so the label
does not identify the dropdown. When `for` is present it takes
precedence over nesting, which is consistent with `label.control` not
being the dropdown. With no associated label and, as observed, no other
naming source producing a value, Chrome computed an empty accessible name.

AV-017 does not separately verify whether any element with the id
`creditCardType` exists on the page; this is not established either way.

Observed evidence is limited to Chrome's computed accessible name and
the DOM `label.control` relationship. The likely user impact is inferred:
assistive technology may announce the dropdown without a name, and
clicking the "Card Type" text may not focus the dropdown. No actual
screen reader or label-click behavior was tested.

## Relevant accessibility references

This is an assessment against relevant criteria, not a complete WCAG
compliance audit.

- [WCAG 2.2 SC 1.3.1 — Info and Relationships](https://www.w3.org/WAI/WCAG22/Understanding/info-and-relationships.html):
  the visible label-to-control relationship is not programmatically
  determinable.
- [WCAG 2.2 SC 2.5.3 — Label in Name](https://www.w3.org/WAI/WCAG22/Understanding/label-in-name.html):
  the accessible name does not contain the visible label text.
- [WCAG 2.2 SC 4.1.2 — Name, Role, Value](https://www.w3.org/WAI/WCAG22/Understanding/name-role-value.html):
  the form control has no programmatically determinable name.
- [HTML Technique H44](https://www.w3.org/WAI/WCAG22/Techniques/html/H44):
  using `label` elements to associate text labels with form controls.

## Suggested remediation

Proposed application-side correction, to be verified after
implementation: align the existing label's `for` attribute with the
actual dropdown `id`.

```html
<label for="cardType">Card Type</label>
```

## Retest criteria

- AV-017 passes both accessibility assertions.
- AV-016 continues to pass.
- Existing card type selection behavior remains unchanged.
