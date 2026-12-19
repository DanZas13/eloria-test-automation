# BD-001 — Purchase page shows flight details inconsistent with the selection

| Property | Value |
|---|---|
| Application | [BlazeDemo](https://blazedemo.com/) |
| Workflow | Boston to London, flight results to purchase page |
| Status | Observed for two distinct selections |
| Root cause | Undetermined |
| Related coverage | [Checkpoint 010 — AV-002](../../ENGINEERING_LOG.md#checkpoint-010--december-18-2026-pacific-time) |

## Summary

Selecting flight 9696 or flight 43 produced a request with the
corresponding flight data. Both HTML responses described the same
unrelated flight from TLV to SFO. The mismatch was visible in the
response body before any passenger or payment information was entered.

## Steps to reproduce

1. Open [BlazeDemo](https://blazedemo.com/) in Chrome. Open the
   DevTools Network panel and enable Preserve log.
2. Select Boston as the departure and London as the destination.
   Submit **Find Flights**.
3. Record the flight number, airline and displayed price of flight
   9696. Click **Choose This Flight** in that row.
4. In Network, select the document request to `POST /purchase.php`.
   Compare its **Payload** form data with the selected row. Inspect
   **Response** for the route, airline, flight number and price.
5. Repeat the Boston-to-London search and select flight 43. Compare
   each response with its own request, then compare the two summaries.
6. Stop at the purchase page. Leave the fields empty and do not click
   **Purchase Flight**.

If the inventory has changed, use two distinct available flights and
record the new values separately.

## Expected result

Each purchase summary should identify the selected Boston-to-London
flight. The airline, flight number and base fare should agree with
the selected row and the submitted data. Compare the base price
separately from fees, taxes and the final total.

## Actual result and evidence

The following tables summarize the manual Chrome DevTools observations.
They show the relevant values from the two requests and responses.
Raw network captures are not attached.

### Selected rows and request payloads

Both requests targeted `POST /purchase.php`. The submitted values
matched the corresponding results rows.

| Selection | Displayed fare | `fromPort` | `toPort` | `flight` | `airline` | `price` |
|---|---:|---|---|---|---|---:|
| A | $200.98 | Boston | London | 9696 | Aer Lingus | 200.98 |
| B | $472.56 | Boston | London | 43 | Virgin America | 472.56 |

### Flight details in the returned HTML

| Response to | Route | Airline | Flight number | Price |
|---|---|---|---|---:|
| A — flight 9696 | TLV to SFO | United | UA954 | 400 |
| B — flight 43 | TLV to SFO | United | UA954 | 400 |

The flight fields matched across the two responses. No comparison
of the complete HTML bodies was recorded.

A separate read-only GET of `/purchase.php` also displayed these
details. That observation confirms the content of the directly
loaded page. The two flight-specific POST comparisons come from the
manual investigation. The evidence does not establish why the
responses contained the same flight details.

## Impact

A user cannot reliably confirm the selected route, flight or fare
on the purchase page in these scenarios. A navigation-only check can
pass while the summary is inconsistent. No purchase was submitted,
so the effect on a completed booking or charge is unknown.

## Coverage and retest criteria

AV-001 checks the flight search results. AV-002 verifies the selected
button's owning row, purchase page navigation and control availability.
Neither test captures the POST body or checks the returned flight
summary. The observed incorrect values are defect evidence only.

The investigation covered two flights on one route. To verify a fix,
repeat both selections and confirm that each response and visible
summary agree with the corresponding request and selected row.
Stop before submitting a purchase.
