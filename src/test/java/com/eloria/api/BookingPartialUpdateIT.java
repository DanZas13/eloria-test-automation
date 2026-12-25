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
 * API-003 - Partial booking update and data integrity verification.
 * Authenticates, creates one synthetic booking with depositpaid=true, verifies the creation response and the
 * persisted baseline, then sends a PATCH that changes only depositpaid to false. The PATCH response and the
 * persisted record afterwards are each verified independently against the updated fixture, so only
 * depositpaid may change and the six other fields must keep their values and JSON types.
 * Expected values never come from a server response; only the booking ID and the token are taken from the server.
 * Credentials are read from environment variables, never from system properties or source code.
 */
public class BookingPartialUpdateIT {
    private static final String SCENARIO_ID = "API-003";

    private static final String USERNAME_VARIABLE = "RESTFUL_BOOKER_USERNAME";
    private static final String PASSWORD_VARIABLE = "RESTFUL_BOOKER_PASSWORD";

    /** The intended partial update, exactly as it must be sent. */
    private static final String PATCH_BODY = "{\"depositpaid\":false}";
    private static final String ORIGINAL_DEPOSIT_TOKEN = "\"depositpaid\": true,";

    private static final String PRECONDITION_CONTEXT = SCENARIO_ID + " [Precondition - fixtures]: ";
    private static final String CREDENTIALS_CONTEXT = SCENARIO_ID + " [Precondition - credentials]: ";

    private static final String STAGE_1 = "Stage 1 - POST /auth request";
    private static final String STAGE_2 = "Stage 2 - POST /auth response";
    private static final String STAGE_3 = "Stage 3 - POST /booking request";
    private static final String STAGE_4 = "Stage 4 - POST /booking response";

    @Test(description = "API-003 - Verify partial booking update and data integrity")
    public void verifyPartialBookingUpdateAndDataIntegrity() {
        // One marker per invocation, generated locally before any request.
        String runMarker = UUID.randomUUID().toString();

        // Original state: literal request body and, defined separately, its expected values.
        String originalRequestBody = """
                {
                  "firstname": "Lia",
                  "lastname": "Eloria",
                  "totalprice": 475,
                  "depositpaid": true,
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
                true,                        // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        // Updated state: the exact PATCH body and all seven expected values, defined independently.
        BookingFixture updated = new BookingFixture(
                "{\"depositpaid\":false}",   // PATCH request body
                "Lia",                       // firstname
                "Eloria",                    // lastname
                new BigDecimal("475"),       // totalprice
                false,                       // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        verifyFixturePreconditions(runMarker, original, updated);

        // Credentials stay in local variables; they are never logged, stored or included in a message.
        String username = System.getenv(USERNAME_VARIABLE);
        String password = System.getenv(PASSWORD_VARIABLE);
        requireCredential(USERNAME_VARIABLE, username);
        requireCredential(PASSWORD_VARIABLE, password);

        // Phase A soft assertions. Still empty during authentication, so a hard authentication
        // failure is reported on its own.
        SoftAssert baseline = new SoftAssert();

        // Stages 1-2 - authenticate; the token stays local to this invocation
        String stage = STAGE_1;
        String token;
        try {
            Response authResponse = BookingApiSupport.requestAuthToken(username, password);
            stage = STAGE_2;
            token = BookingApiSupport.requireAuthToken(SCENARIO_ID + " [" + STAGE_2 + "]: ", authResponse);
        } catch (AssertionError | Exception hardFailure) {
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, baseline);
        }

        // Phase A - Stages 3-6: create the booking and verify the creation response and the persisted baseline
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

        // Gate: any Phase A field failure stops the test here, so PATCH is never sent for an unverified baseline.
        baseline.assertAll();

        // Phase B - Stages 7-10: update only depositpaid, then verify the PATCH response and the persisted record
        SoftAssert afterUpdate = new SoftAssert();
        String patchName = "PATCH /booking/" + bookingId;
        String finalGet = "GET /booking/" + bookingId;
        stage = "Stage 7 - " + patchName + " request";
        try {
            Response patched = BookingApiSupport.patchBooking(bookingId, token, updated.requestBody());
            stage = "Stage 8 - " + patchName + " response";
            verifyPatchResponse(afterUpdate, stage, updated, patched);

            stage = "Stage 9 - " + finalGet + " final request";
            Response persisted = BookingApiSupport.retrieveBooking(bookingId);
            stage = "Stage 10 - " + finalGet + " final response";
            verifyRootBooking(afterUpdate, stage, updated, persisted);
        } catch (AssertionError | Exception hardFailure) {
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, afterUpdate);
        }

        afterUpdate.assertAll();
    }

    /**
     * Hard preconditions checked before any request: depositpaid is the only intended difference, the six
     * other expected fields are identical, the run marker is carried correctly, and the PATCH body is exact.
     */
    private static void verifyFixturePreconditions(String runMarker, BookingFixture original, BookingFixture updated) {
        String c = PRECONDITION_CONTEXT;

        // The single intended change
        Assert.assertTrue(original.depositPaid(), c + "original expected depositpaid must be true");
        Assert.assertFalse(updated.depositPaid(), c + "updated expected depositpaid must be false");

        // The six other expected fields identical; money compared exactly (no floating point)
        Assert.assertEquals(updated.firstname(), original.firstname(), c + "expected firstname must be identical");
        Assert.assertEquals(updated.lastname(), original.lastname(), c + "expected lastname must be identical");
        Assert.assertTrue(original.totalPrice().compareTo(new BigDecimal("475")) == 0,
                c + "original expected totalprice must be exactly 475 but is "
                        + original.totalPrice().toPlainString());
        Assert.assertTrue(updated.totalPrice().compareTo(original.totalPrice()) == 0,
                c + "expected totalprice must be identical but is " + original.totalPrice().toPlainString()
                        + " (original) and " + updated.totalPrice().toPlainString() + " (updated)");
        Assert.assertEquals(updated.checkin(), original.checkin(), c + "expected bookingdates.checkin must be identical");
        Assert.assertEquals(updated.checkout(), original.checkout(), c + "expected bookingdates.checkout must be identical");
        Assert.assertEquals(updated.additionalNeeds(), original.additionalNeeds(),
                c + "expected additionalneeds must be identical");

        // Per-run marker: in both expected values, and exactly once in the POST body
        String expectedNeeds = "Breakfast-" + runMarker;
        Assert.assertEquals(original.additionalNeeds(), expectedNeeds,
                c + "original expected additionalneeds must carry the run marker");
        Assert.assertEquals(updated.additionalNeeds(), expectedNeeds,
                c + "updated expected additionalneeds must carry the run marker");
        String markerToken = "\"additionalneeds\": \"" + expectedNeeds + "\"";
        Assert.assertTrue(occursOnce(original.requestBody(), markerToken),
                c + "POST request body must contain the run marker in additionalneeds exactly once");
        Assert.assertTrue(occursOnce(original.requestBody(), runMarker),
                c + "the run marker must occur exactly once in the POST request body");

        // The POST body requests depositpaid=true
        Assert.assertTrue(occursOnce(original.requestBody(), ORIGINAL_DEPOSIT_TOKEN),
                c + "POST request body must contain " + ORIGINAL_DEPOSIT_TOKEN + " exactly once");

        // The PATCH body is exactly the intended JSON: one field, depositpaid, with the JSON boolean false
        Assert.assertEquals(updated.requestBody(), PATCH_BODY, c + "PATCH request body must be exactly " + PATCH_BODY);
        Object patchRoot = JsonPath.from(updated.requestBody()).get("$");
        Assert.assertTrue(patchRoot instanceof Map<?, ?> patchFields
                        && patchFields.size() == 1
                        && Boolean.FALSE.equals(patchFields.get("depositpaid")),
                c + "PATCH request body must be a JSON object whose only field is depositpaid=false");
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
     * Verifies the authenticated PATCH /booking/{id} response: structure through the redacted check, so no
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
