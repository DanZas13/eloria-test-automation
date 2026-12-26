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
 * API-004 - Booking update isolation and cross-record data integrity verification.
 * Authenticates, creates two synthetic bookings that differ only in additionalneeds (per-booking markers),
 * verifies both creation responses and both persisted baselines, then sends a PATCH that changes only
 * depositpaid of Booking A to false. Afterwards Booking B is verified against its original fixture and
 * Booking A against its updated fixture, so an update reaching the wrong record, both records or no
 * persisted record is detected, as is any change to another business field.
 * Expected values never come from a server response; only the booking IDs and the token are taken from
 * the server. Credentials are read from environment variables, never from system properties or source code.
 */
public class BookingUpdateIsolationIT {
    private static final String SCENARIO_ID = "API-004";
    private static final String BOOKING_A = "Booking A";
    private static final String BOOKING_B = "Booking B";

    private static final String USERNAME_VARIABLE = "RESTFUL_BOOKER_USERNAME";
    private static final String PASSWORD_VARIABLE = "RESTFUL_BOOKER_PASSWORD";

    /** The intended partial update of Booking A, exactly as it must be sent. */
    private static final String PATCH_BODY = "{\"depositpaid\":false}";
    private static final String ORIGINAL_DEPOSIT_TOKEN = "\"depositpaid\": true,";

    private static final String PRECONDITION_CONTEXT = SCENARIO_ID + " [Precondition - fixtures]: ";
    private static final String CREDENTIALS_CONTEXT = SCENARIO_ID + " [Precondition - credentials]: ";

    private static final String STAGE_1 = "Stage 1 - POST /auth request";
    private static final String STAGE_2 = "Stage 2 - POST /auth response";
    private static final String STAGE_3 = BOOKING_A + " - Stage 3 - POST /booking request";
    private static final String STAGE_4 = BOOKING_A + " - Stage 4 - POST /booking response";
    private static final String STAGE_5 = BOOKING_B + " - Stage 5 - POST /booking request";
    private static final String STAGE_6 = BOOKING_B + " - Stage 6 - POST /booking response";
    private static final String STAGE_7 = "Stage 7 - booking identity check";

    @Test(description = "API-004 - Verify booking update isolation and cross-record data integrity")
    public void verifyBookingUpdateIsolationAndDataIntegrity() {
        // One UUID per invocation, generated locally before any request; each booking gets its own marker.
        String runMarker = UUID.randomUUID().toString();

        // Booking A, original state: literal request body and, defined separately, its expected values.
        String requestBodyA = """
                {
                  "firstname": "Lia",
                  "lastname": "Eloria",
                  "totalprice": 475,
                  "depositpaid": true,
                  "bookingdates": {
                    "checkin": "2027-03-10",
                    "checkout": "2027-03-15"
                  },
                  "additionalneeds": "Breakfast-%s-A"
                }
                """.formatted(runMarker);
        BookingFixture originalA = new BookingFixture(
                requestBodyA,
                "Lia",                              // firstname
                "Eloria",                           // lastname
                new BigDecimal("475"),              // totalprice
                true,                               // depositpaid
                "2027-03-10",                       // bookingdates.checkin
                "2027-03-15",                       // bookingdates.checkout
                "Breakfast-" + runMarker + "-A");   // additionalneeds

        // Booking B: independent literal request body and expected values; differs from A only in additionalneeds.
        String requestBodyB = """
                {
                  "firstname": "Lia",
                  "lastname": "Eloria",
                  "totalprice": 475,
                  "depositpaid": true,
                  "bookingdates": {
                    "checkin": "2027-03-10",
                    "checkout": "2027-03-15"
                  },
                  "additionalneeds": "Breakfast-%s-B"
                }
                """.formatted(runMarker);
        BookingFixture originalB = new BookingFixture(
                requestBodyB,
                "Lia",                              // firstname
                "Eloria",                           // lastname
                new BigDecimal("475"),              // totalprice
                true,                               // depositpaid
                "2027-03-10",                       // bookingdates.checkin
                "2027-03-15",                       // bookingdates.checkout
                "Breakfast-" + runMarker + "-B");   // additionalneeds

        // Booking A, updated state: the exact PATCH body and all seven expected values, defined independently.
        BookingFixture updatedA = new BookingFixture(
                "{\"depositpaid\":false}",          // PATCH request body
                "Lia",                              // firstname
                "Eloria",                           // lastname
                new BigDecimal("475"),              // totalprice
                false,                              // depositpaid
                "2027-03-10",                       // bookingdates.checkin
                "2027-03-15",                       // bookingdates.checkout
                "Breakfast-" + runMarker + "-A");   // additionalneeds

        verifyFixturePreconditions(runMarker, originalA, originalB, updatedA);

        // Credentials stay in local variables; they are never logged, stored or included in a message.
        String username = System.getenv(USERNAME_VARIABLE);
        String password = System.getenv(PASSWORD_VARIABLE);
        requireCredential(USERNAME_VARIABLE, username);
        requireCredential(PASSWORD_VARIABLE, password);

        // Baseline soft assertions. Still empty during authentication, so a hard authentication
        // failure is reported on its own.
        SoftAssert baseline = new SoftAssert();

        // Stages 1-2 - authenticate; the token stays local to this invocation and is sent only with the PATCH
        String stage = STAGE_1;
        String token;
        try {
            Response authResponse = BookingApiSupport.requestAuthToken(username, password);
            stage = STAGE_2;
            token = BookingApiSupport.requireAuthToken(SCENARIO_ID + " [" + STAGE_2 + "]: ", authResponse);
        } catch (AssertionError | Exception hardFailure) {
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, baseline);
        }

        // Baseline - Stages 3-11: create both bookings, check their identity, verify both persisted baselines
        long bookingIdA;
        long bookingIdB;
        stage = STAGE_3;
        try {
            Response createdA = BookingApiSupport.createBooking(originalA);
            stage = STAGE_4;
            bookingIdA = verifyCreationResponse(baseline, STAGE_4, originalA, createdA);

            stage = STAGE_5;
            Response createdB = BookingApiSupport.createBooking(originalB);
            stage = STAGE_6;
            bookingIdB = verifyCreationResponse(baseline, STAGE_6, originalB, createdB);

            stage = STAGE_7;
            verifyDistinctBookingIds(bookingIdA, bookingIdB);

            // Booking B first, so a creation of B that overwrote A is visible in both records
            String getB = "GET /booking/" + bookingIdB;
            stage = BOOKING_B + " - Stage 8 - " + getB + " baseline request";
            Response baselineB = BookingApiSupport.retrieveBooking(bookingIdB);
            stage = BOOKING_B + " - Stage 9 - " + getB + " baseline response";
            verifyRootBooking(baseline, stage, originalB, baselineB);

            String getA = "GET /booking/" + bookingIdA;
            stage = BOOKING_A + " - Stage 10 - " + getA + " baseline request";
            Response baselineA = BookingApiSupport.retrieveBooking(bookingIdA);
            stage = BOOKING_A + " - Stage 11 - " + getA + " baseline response";
            verifyRootBooking(baseline, stage, originalA, baselineA);
        } catch (AssertionError | Exception hardFailure) {
            // Exception also covers checked I/O exceptions (e.g. ConnectException) that REST Assured can propagate.
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, baseline);
        }

        // Gate: any baseline field failure of either booking stops the test here, so PATCH is never sent.
        baseline.assertAll();

        // After update - Stages 12-17: update only depositpaid of Booking A, then verify both persisted records
        SoftAssert afterUpdate = new SoftAssert();
        String patchA = "PATCH /booking/" + bookingIdA;
        String finalGetB = "GET /booking/" + bookingIdB;
        String finalGetA = "GET /booking/" + bookingIdA;
        stage = BOOKING_A + " - Stage 12 - " + patchA + " request";
        try {
            Response patched = BookingApiSupport.patchBooking(bookingIdA, token, updatedA.requestBody());
            stage = BOOKING_A + " - Stage 13 - " + patchA + " response";
            verifyPatchResponse(afterUpdate, stage, updatedA, patched);

            // Booking B must be unchanged: verified against its ORIGINAL fixture (depositpaid still true)
            stage = BOOKING_B + " - Stage 14 - " + finalGetB + " final request";
            Response persistedB = BookingApiSupport.retrieveBooking(bookingIdB);
            stage = BOOKING_B + " - Stage 15 - " + finalGetB + " final response";
            verifyRootBooking(afterUpdate, stage, originalB, persistedB);

            // Booking A must carry the update: verified against its UPDATED fixture (depositpaid false)
            stage = BOOKING_A + " - Stage 16 - " + finalGetA + " final request";
            Response persistedA = BookingApiSupport.retrieveBooking(bookingIdA);
            stage = BOOKING_A + " - Stage 17 - " + finalGetA + " final response";
            verifyRootBooking(afterUpdate, stage, updatedA, persistedA);
        } catch (AssertionError | Exception hardFailure) {
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, afterUpdate);
        }

        afterUpdate.assertAll();
    }

    /**
     * Hard preconditions checked before any request: intended deposits and prices, Booking A and Booking B
     * differing only in their markers, each marker carried only by its own request body, updated Booking A
     * differing from original Booking A only in depositpaid, and the exact PATCH body.
     */
    private static void verifyFixturePreconditions(String runMarker, BookingFixture originalA,
                                                   BookingFixture originalB, BookingFixture updatedA) {
        String c = PRECONDITION_CONTEXT;

        // Intended deposits
        Assert.assertTrue(originalA.depositPaid(), c + BOOKING_A + " original expected depositpaid must be true");
        Assert.assertTrue(originalB.depositPaid(), c + BOOKING_B + " original expected depositpaid must be true");
        Assert.assertFalse(updatedA.depositPaid(), c + BOOKING_A + " updated expected depositpaid must be false");

        // Intended prices, compared exactly (no floating point)
        BigDecimal intendedPrice = new BigDecimal("475");
        Assert.assertTrue(originalA.totalPrice().compareTo(intendedPrice) == 0,
                c + BOOKING_A + " original expected totalprice must be exactly 475 but is "
                        + originalA.totalPrice().toPlainString());
        Assert.assertTrue(originalB.totalPrice().compareTo(intendedPrice) == 0,
                c + BOOKING_B + " original expected totalprice must be exactly 475 but is "
                        + originalB.totalPrice().toPlainString());

        // Original Booking A and Booking B expectations differ only in additionalneeds
        String ab = " must be identical in " + BOOKING_A + " and " + BOOKING_B + " original expectations";
        Assert.assertEquals(originalB.firstname(), originalA.firstname(), c + "expected firstname" + ab);
        Assert.assertEquals(originalB.lastname(), originalA.lastname(), c + "expected lastname" + ab);
        Assert.assertTrue(originalB.totalPrice().compareTo(originalA.totalPrice()) == 0, c + "expected totalprice" + ab);
        Assert.assertEquals(originalB.depositPaid(), originalA.depositPaid(), c + "expected depositpaid" + ab);
        Assert.assertEquals(originalB.checkin(), originalA.checkin(), c + "expected bookingdates.checkin" + ab);
        Assert.assertEquals(originalB.checkout(), originalA.checkout(), c + "expected bookingdates.checkout" + ab);
        Assert.assertNotEquals(originalB.additionalNeeds(), originalA.additionalNeeds(),
                c + "expected additionalneeds must differ between " + BOOKING_A + " and " + BOOKING_B);

        // Updated Booking A preserves all six non-deposit fields of original Booking A
        String au = " must be identical in " + BOOKING_A + " original and updated expectations";
        Assert.assertEquals(updatedA.firstname(), originalA.firstname(), c + "expected firstname" + au);
        Assert.assertEquals(updatedA.lastname(), originalA.lastname(), c + "expected lastname" + au);
        Assert.assertTrue(updatedA.totalPrice().compareTo(originalA.totalPrice()) == 0,
                c + "expected totalprice" + au + " but is " + originalA.totalPrice().toPlainString()
                        + " (original) and " + updatedA.totalPrice().toPlainString() + " (updated)");
        Assert.assertEquals(updatedA.checkin(), originalA.checkin(), c + "expected bookingdates.checkin" + au);
        Assert.assertEquals(updatedA.checkout(), originalA.checkout(), c + "expected bookingdates.checkout" + au);
        Assert.assertEquals(updatedA.additionalNeeds(), originalA.additionalNeeds(), c + "expected additionalneeds" + au);

        // Distinct per-booking markers, each associated with its own expected values and request body
        String markerA = "Breakfast-" + runMarker + "-A";
        String markerB = "Breakfast-" + runMarker + "-B";
        Assert.assertNotEquals(markerA, markerB, c + "the markers of " + BOOKING_A + " and " + BOOKING_B
                + " must be distinct");
        Assert.assertEquals(originalA.additionalNeeds(), markerA,
                c + BOOKING_A + " original expected additionalneeds must carry the " + BOOKING_A + " marker");
        Assert.assertEquals(updatedA.additionalNeeds(), markerA,
                c + BOOKING_A + " updated expected additionalneeds must carry the " + BOOKING_A + " marker");
        Assert.assertEquals(originalB.additionalNeeds(), markerB,
                c + BOOKING_B + " original expected additionalneeds must carry the " + BOOKING_B + " marker");

        String needsTokenA = "\"additionalneeds\": \"" + markerA + "\"";
        String needsTokenB = "\"additionalneeds\": \"" + markerB + "\"";
        Assert.assertTrue(occursOnce(originalA.requestBody(), needsTokenA),
                c + BOOKING_A + " POST request body must contain its own marker in additionalneeds exactly once");
        Assert.assertTrue(occursOnce(originalB.requestBody(), needsTokenB),
                c + BOOKING_B + " POST request body must contain its own marker in additionalneeds exactly once");
        Assert.assertTrue(occursOnce(originalA.requestBody(), runMarker),
                c + "the run UUID must occur exactly once in the " + BOOKING_A + " POST request body");
        Assert.assertTrue(occursOnce(originalB.requestBody(), runMarker),
                c + "the run UUID must occur exactly once in the " + BOOKING_B + " POST request body");
        Assert.assertFalse(originalA.requestBody().contains(markerB),
                c + BOOKING_A + " POST request body must not contain the " + BOOKING_B + " marker");
        Assert.assertFalse(originalB.requestBody().contains(markerA),
                c + BOOKING_B + " POST request body must not contain the " + BOOKING_A + " marker");

        // Both POST bodies request depositpaid=true, and the bodies differ only in additionalneeds
        Assert.assertTrue(occursOnce(originalA.requestBody(), ORIGINAL_DEPOSIT_TOKEN),
                c + BOOKING_A + " POST request body must contain " + ORIGINAL_DEPOSIT_TOKEN + " exactly once");
        Assert.assertTrue(occursOnce(originalB.requestBody(), ORIGINAL_DEPOSIT_TOKEN),
                c + BOOKING_B + " POST request body must contain " + ORIGINAL_DEPOSIT_TOKEN + " exactly once");
        Assert.assertTrue(originalA.requestBody().replace(needsTokenA, needsTokenB).equals(originalB.requestBody()),
                c + "POST request bodies must differ only in additionalneeds (bodies not shown)");

        // The PATCH body is exactly the intended JSON: one field, depositpaid, with the JSON boolean false
        Assert.assertTrue(
                PATCH_BODY.equals(updatedA.requestBody()),
                c + "PATCH request body must match the approved "
                        + "single-field update (body not shown)");
        Object patchRoot = JsonPath.from(updatedA.requestBody()).get("$");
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

    /** Hard identity check: both booking IDs positive and distinct. */
    private static void verifyDistinctBookingIds(long bookingIdA, long bookingIdB) {
        String context = SCENARIO_ID + " [" + STAGE_7 + "]: ";
        Assert.assertTrue(bookingIdA > 0 && bookingIdB > 0,
                context + "booking IDs expected positive but found " + BOOKING_A + " bookingid "
                        + bookingIdA + ", " + BOOKING_B + " bookingid " + bookingIdB);
        Assert.assertTrue(bookingIdA != bookingIdB,
                context + "booking ID collision: " + BOOKING_A + " bookingid " + bookingIdA
                        + " and " + BOOKING_B + " bookingid " + bookingIdB + " expected distinct but are equal");
    }

    /** Verifies a POST /booking response: structure, positive bookingid, nested booking object against the fixture. */
    private static long verifyCreationResponse(SoftAssert softly, String stageName, BookingFixture expected,
                                               Response created) {
        String context = SCENARIO_ID + " [" + stageName + "]: ";
        Map<?, ?> root = BookingApiSupport.requireJsonObjectResponse(context, created);
        long bookingId = BookingApiSupport.requirePositiveBookingId(context, root);
        String idContext = SCENARIO_ID + " [" + stageName + ", bookingid " + bookingId + "]: ";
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
