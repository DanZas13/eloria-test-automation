package com.eloria.api;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * API-005 - Sequential booking updates and data integrity verification.
 * Authenticates, creates one synthetic booking (totalprice 475, depositpaid false), verifies the creation response
 * and the persisted baseline, then applies two single-field PATCH requests to the same booking: first totalprice
 * to 575, then depositpaid to true. Each PATCH response and each subsequent persisted record is verified against
 * an independently defined expected state, so a later update that silently reverts or loses an earlier persisted
 * change is detected. The second PATCH deliberately omits totalprice, so it cannot mask a lost price update.
 * Expected values never come from a server response; only the booking ID and the token are taken from the server.
 * Credentials are read from environment variables, never from system properties or source code.
 */
public class BookingSequentialUpdateIT {
    private static final String SCENARIO_ID = "API-005";

    private static final String USERNAME_VARIABLE = "RESTFUL_BOOKER_USERNAME";
    private static final String PASSWORD_VARIABLE = "RESTFUL_BOOKER_PASSWORD";

    /** The approved first update: only totalprice, as the JSON number 575. */
    private static final String PRICE_PATCH_BODY = "{\"totalprice\":575}";
    /** The approved second update: only depositpaid, as the JSON boolean true; deliberately without totalprice. */
    private static final String DEPOSIT_PATCH_BODY = "{\"depositpaid\":true}";

    private static final String ORIGINAL_PRICE_TOKEN = "\"totalprice\": 475,";
    private static final String ORIGINAL_DEPOSIT_TOKEN = "\"depositpaid\": false,";

    private static final String PRECONDITION_CONTEXT = SCENARIO_ID + " [Precondition - fixtures]: ";
    private static final String CREDENTIALS_CONTEXT = SCENARIO_ID + " [Precondition - credentials]: ";

    private static final String STAGE_1 = "Stage 1 - POST /auth request";
    private static final String STAGE_2 = "Stage 2 - POST /auth response";
    private static final String STAGE_3 = "Stage 3 - POST /booking request";
    private static final String STAGE_4 = "Stage 4 - POST /booking response";

    @Test(description = "API-005 - Verify sequential booking updates and data integrity")
    public void verifySequentialBookingUpdatesAndDataIntegrity() {
        // One marker per invocation, generated locally before any request; shared by all three states.
        String runMarker = UUID.randomUUID().toString();

        // State 1 - original: literal creation request body and, defined separately, its expected values.
        String originalRequestBody = """
                {
                  "firstname": "Lia",
                  "lastname": "Eloria",
                  "totalprice": 475,
                  "depositpaid": false,
                  "bookingdates": {
                    "checkin": "2027-03-10",
                    "checkout": "2027-03-15"
                  },
                  "additionalneeds": "Breakfast-%s"
                }
                """.formatted(runMarker);
        BookingFixture original = new BookingFixture(
                originalRequestBody,
                "Lia",                       // firstname
                "Eloria",                    // lastname
                new BigDecimal("475"),       // totalprice
                false,                       // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        // State 2 - after the price update: the exact first PATCH body and all seven expected values.
        BookingFixture afterPrice = new BookingFixture(
                "{\"totalprice\":575}",      // first PATCH request body
                "Lia",                       // firstname
                "Eloria",                    // lastname
                new BigDecimal("575"),       // totalprice
                false,                       // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        // State 3 - after the deposit update: the exact second PATCH body and all seven expected values.
        BookingFixture afterDeposit = new BookingFixture(
                "{\"depositpaid\":true}",    // second PATCH request body
                "Lia",                       // firstname
                "Eloria",                    // lastname
                new BigDecimal("575"),       // totalprice
                true,                        // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        verifyFixturePreconditions(runMarker, original, afterPrice, afterDeposit);

        // Credentials stay in local variables; they are never logged, stored or included in a message.
        String username = System.getenv(USERNAME_VARIABLE);
        String password = System.getenv(PASSWORD_VARIABLE);
        requireCredential(USERNAME_VARIABLE, username);
        requireCredential(PASSWORD_VARIABLE, password);

        // Baseline soft assertions. Still empty during authentication, so a hard authentication
        // failure is reported on its own.
        SoftAssert baseline = new SoftAssert();

        // Stages 1-2 - authenticate; the token stays local to this invocation and is sent only with the PATCHes
        String stage = STAGE_1;
        String token;
        try {
            Response authResponse = BookingApiSupport.requestAuthToken(username, password);
            stage = STAGE_2;
            token = BookingApiSupport.requireAuthToken(SCENARIO_ID + " [" + STAGE_2 + "]: ", authResponse);
        } catch (AssertionError | Exception hardFailure) {
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, baseline);
        }

        // Baseline - Stages 3-6: create the booking and verify the creation response and the persisted baseline
        long bookingId;
        stage = STAGE_3;
        try {
            Response created = BookingApiSupport.createBooking(original);
            stage = STAGE_4;
            bookingId = verifyCreationResponse(baseline, original, created);

            String baselineGet = "GET /booking/" + bookingId;
            stage = "Stage 5 - " + baselineGet + " baseline request";
            Response retrieved = BookingApiSupport.retrieveBooking(bookingId);
            stage = "Stage 6 - " + baselineGet + " baseline response";
            verifyRootBooking(baseline, stage, original, retrieved);
        } catch (AssertionError | Exception hardFailure) {
            // Exception also covers checked I/O exceptions (e.g. ConnectException) that REST Assured can propagate.
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, baseline);
        }

        // Gate 1: any baseline failure stops the test here, so the first PATCH is never sent for an unverified booking.
        baseline.assertAll();

        String patchName = "PATCH /booking/" + bookingId;
        String getName = "GET /booking/" + bookingId;

        // Price update - Stages 7-10: change only totalprice, then verify the PATCH response and the persisted record
        SoftAssert afterPriceUpdate = new SoftAssert();
        stage = "Stage 7 - " + patchName + " price update request";
        try {
            Response pricePatched = BookingApiSupport.patchBooking(bookingId, token, afterPrice.requestBody());
            stage = "Stage 8 - " + patchName + " price update response";
            verifyPatchResponse(afterPriceUpdate, stage, afterPrice, pricePatched);

            stage = "Stage 9 - " + getName + " intermediate request";
            Response intermediate = BookingApiSupport.retrieveBooking(bookingId);
            stage = "Stage 10 - " + getName + " intermediate response";
            verifyRootBooking(afterPriceUpdate, stage, afterPrice, intermediate);
        } catch (AssertionError | Exception hardFailure) {
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, afterPriceUpdate);
        }

        // Gate 2: the second PATCH is never sent unless the price update was acknowledged and persisted correctly.
        afterPriceUpdate.assertAll();

        // Deposit update - Stages 11-14: change only depositpaid, then verify the PATCH response and the final record
        SoftAssert afterDepositUpdate = new SoftAssert();
        stage = "Stage 11 - " + patchName + " deposit update request";
        try {
            Response depositPatched = BookingApiSupport.patchBooking(bookingId, token, afterDeposit.requestBody());
            stage = "Stage 12 - " + patchName + " deposit update response";
            verifyPatchResponse(afterDepositUpdate, stage, afterDeposit, depositPatched);

            stage = "Stage 13 - " + getName + " final request";
            Response persisted = BookingApiSupport.retrieveBooking(bookingId);
            stage = "Stage 14 - " + getName + " final response";
            verifyRootBooking(afterDepositUpdate, stage, afterDeposit, persisted);
        } catch (AssertionError | Exception hardFailure) {
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, afterDepositUpdate);
        }

        afterDepositUpdate.assertAll();
    }

    /**
     * Hard preconditions checked before any request: the intended prices and deposit sequence, exactly one changed
     * field per transition, the run marker in all three states and once in the POST body, the requested original
     * values, and two exact single-field PATCH bodies. No message contains a complete request body.
     */
    private static void verifyFixturePreconditions(String runMarker, BookingFixture original,
                                                   BookingFixture afterPrice, BookingFixture afterDeposit) {
        String c = PRECONDITION_CONTEXT;

        // 1-2. Intended prices, compared exactly (no floating point)
        Assert.assertTrue(original.totalPrice().compareTo(new BigDecimal("475")) == 0,
                c + "State 1 expected totalprice must be exactly 475 but is " + original.totalPrice().toPlainString());
        Assert.assertTrue(afterPrice.totalPrice().compareTo(new BigDecimal("575")) == 0,
                c + "State 2 expected totalprice must be exactly 575 but is " + afterPrice.totalPrice().toPlainString());
        Assert.assertTrue(afterDeposit.totalPrice().compareTo(new BigDecimal("575")) == 0,
                c + "State 3 expected totalprice must be exactly 575 but is "
                        + afterDeposit.totalPrice().toPlainString());

        // 3. Deposit sequence false, false, true
        Assert.assertFalse(original.depositPaid(), c + "State 1 expected depositpaid must be false");
        Assert.assertFalse(afterPrice.depositPaid(), c + "State 2 expected depositpaid must be false");
        Assert.assertTrue(afterDeposit.depositPaid(), c + "State 3 expected depositpaid must be true");

        // 4 and 6. State 1 -> State 2: only totalprice changes
        String s12 = " must be identical in State 1 and State 2";
        Assert.assertTrue(afterPrice.totalPrice().compareTo(original.totalPrice()) != 0,
                c + "expected totalprice must differ between State 1 and State 2");
        Assert.assertEquals(afterPrice.firstname(), original.firstname(), c + "expected firstname" + s12);
        Assert.assertEquals(afterPrice.lastname(), original.lastname(), c + "expected lastname" + s12);
        Assert.assertEquals(afterPrice.depositPaid(), original.depositPaid(), c + "expected depositpaid" + s12);
        Assert.assertEquals(afterPrice.checkin(), original.checkin(), c + "expected bookingdates.checkin" + s12);
        Assert.assertEquals(afterPrice.checkout(), original.checkout(), c + "expected bookingdates.checkout" + s12);
        Assert.assertEquals(afterPrice.additionalNeeds(), original.additionalNeeds(), c + "expected additionalneeds" + s12);

        // 5 and 6. State 2 -> State 3: only depositpaid changes
        String s23 = " must be identical in State 2 and State 3";
        Assert.assertNotEquals(afterDeposit.depositPaid(), afterPrice.depositPaid(),
                c + "expected depositpaid must differ between State 2 and State 3");
        Assert.assertEquals(afterDeposit.firstname(), afterPrice.firstname(), c + "expected firstname" + s23);
        Assert.assertEquals(afterDeposit.lastname(), afterPrice.lastname(), c + "expected lastname" + s23);
        Assert.assertTrue(afterDeposit.totalPrice().compareTo(afterPrice.totalPrice()) == 0,
                c + "expected totalprice" + s23 + " but is " + afterPrice.totalPrice().toPlainString()
                        + " (State 2) and " + afterDeposit.totalPrice().toPlainString() + " (State 3)");
        Assert.assertEquals(afterDeposit.checkin(), afterPrice.checkin(), c + "expected bookingdates.checkin" + s23);
        Assert.assertEquals(afterDeposit.checkout(), afterPrice.checkout(), c + "expected bookingdates.checkout" + s23);
        Assert.assertEquals(afterDeposit.additionalNeeds(), afterPrice.additionalNeeds(),
                c + "expected additionalneeds" + s23);

        // 7. The same intended run marker in all three states
        String expectedNeeds = "Breakfast-" + runMarker;
        Assert.assertEquals(original.additionalNeeds(), expectedNeeds,
                c + "State 1 expected additionalneeds must carry the run marker");
        Assert.assertEquals(afterPrice.additionalNeeds(), expectedNeeds,
                c + "State 2 expected additionalneeds must carry the run marker");
        Assert.assertEquals(afterDeposit.additionalNeeds(), expectedNeeds,
                c + "State 3 expected additionalneeds must carry the run marker");

        // 8. The POST body: marker exactly once, original price 475 and depositpaid false requested
        String markerToken = "\"additionalneeds\": \"" + expectedNeeds + "\"";
        Assert.assertTrue(occursOnce(original.requestBody(), markerToken),
                c + "POST request body must contain the run marker in additionalneeds exactly once");
        Assert.assertTrue(occursOnce(original.requestBody(), runMarker),
                c + "the run marker must occur exactly once in the POST request body");
        Assert.assertTrue(occursOnce(original.requestBody(), ORIGINAL_PRICE_TOKEN),
                c + "POST request body must contain " + ORIGINAL_PRICE_TOKEN + " exactly once");
        Assert.assertTrue(occursOnce(original.requestBody(), ORIGINAL_DEPOSIT_TOKEN),
                c + "POST request body must contain " + ORIGINAL_DEPOSIT_TOKEN + " exactly once");

        // 9. First PATCH: exact approved body, one field, totalprice as the JSON number 575
        Assert.assertTrue(
                PRICE_PATCH_BODY.equals(afterPrice.requestBody()),
                c + "first PATCH request body must match the approved "
                        + "single-field price update (body not shown)");
        Object priceRoot = JsonPath.from(afterPrice.requestBody()).get("$");
        Assert.assertTrue(priceRoot instanceof Map<?, ?> priceFields
                        && priceFields.size() == 1
                        && priceFields.get("totalprice") instanceof Number price
                        && new BigDecimal(price.toString()).compareTo(new BigDecimal("575")) == 0,
                c + "first PATCH request body must be a JSON object whose only field is totalprice"
                        + " with the JSON number 575");

        // 10. Second PATCH: exact approved body, one field, depositpaid as the JSON boolean true, no totalprice
        Assert.assertTrue(
                DEPOSIT_PATCH_BODY.equals(afterDeposit.requestBody()),
                c + "second PATCH request body must match the approved "
                        + "single-field deposit update (body not shown)");
        Object depositRoot = JsonPath.from(afterDeposit.requestBody()).get("$");
        Assert.assertTrue(depositRoot instanceof Map<?, ?> depositFields
                        && depositFields.size() == 1
                        && Boolean.TRUE.equals(depositFields.get("depositpaid")),
                c + "second PATCH request body must be a JSON object whose only field is depositpaid"
                        + " with the JSON boolean true");
        Assert.assertFalse(afterDeposit.requestBody().contains("totalprice"),
                c + "second PATCH request body must not contain totalprice");
    }

    /** Hard failure before any request when a credential variable is missing or blank; the value is never shown. */
    private static void requireCredential(String variable, String value) {
        Assert.assertTrue(value != null && !value.isBlank(),
                CREDENTIALS_CONTEXT + "environment variable " + variable
                        + " must be set to a nonblank value (value not shown)");
    }

    /** Verifies a POST /booking response: structure, positive bookingid, nested booking object against the fixture. */
    private static long verifyCreationResponse(SoftAssert softly, BookingFixture expected, Response created) {
        String context = SCENARIO_ID + " [" + STAGE_4 + "]: ";
        Map<?, ?> root = BookingApiSupport.requireJsonObjectResponse(context, created);
        long bookingId = BookingApiSupport.requirePositiveBookingId(context, root);
        String idContext = SCENARIO_ID + " [" + STAGE_4 + ", bookingid " + bookingId + "]: ";
        Map<?, ?> booking = BookingApiSupport.requireObjectField(idContext, root, "booking");
        BookingApiSupport.verifyBookingFields(softly, idContext, expected, booking);
        return bookingId;
    }

    /** Verifies a GET /booking/{id} response: structure, root-level booking object against the fixture. */
    private static void verifyRootBooking(SoftAssert softly, String stageName, BookingFixture expected,
                                          Response response) {
        String context = SCENARIO_ID + " [" + stageName + "]: ";
        Map<?, ?> booking = BookingApiSupport.requireJsonObjectResponse(context, response);
        BookingApiSupport.verifyBookingFields(softly, context, expected, booking);
    }

    /**
     * Verifies an authenticated PATCH /booking/{id} response: structure through the redacted check, so no
     * third-party message or cause can reach the reports, then the root-level booking fields against the fixture.
     */
    private static void verifyPatchResponse(SoftAssert softly, String stageName, BookingFixture expected,
                                            Response response) {
        String context = SCENARIO_ID + " [" + stageName + "]: ";
        Map<?, ?> booking = BookingApiSupport.requireRedactedJsonObjectResponse(context, response);
        BookingApiSupport.verifyBookingFields(softly, context, expected, booking);
    }

    private static boolean occursOnce(String text, String token) {
        int first = text.indexOf(token);
        return first >= 0 && first == text.lastIndexOf(token);
    }
}
