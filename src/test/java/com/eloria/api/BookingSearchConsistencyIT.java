package com.eloria.api;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * API-006 - Booking search consistency after a last-name update.
 * Authenticates, creates one synthetic booking with the misspelled last name Elroia, verifies the creation response
 * and the persisted baseline, and checks that a search by first and last name finds the booking under Elroia
 * exactly once and not at all under Eloria. After a gate, one PATCH corrects only the last name to Eloria; the PATCH
 * response and the persisted record are verified, and the two searches are repeated with the expected counts
 * reversed. Detects a booking that stays searchable under the old name, cannot be found under the new name, is
 * found under both or neither, or appears more than once. A unique run marker in the first name keeps the searches
 * specific to this invocation. Expected values never come from a server response; only the booking ID and the
 * token are taken from the server. Credentials are read from environment variables, never from source code.
 */
public class BookingSearchConsistencyIT {
    private static final String SCENARIO_ID = "API-006";

    private static final String USERNAME_VARIABLE = "RESTFUL_BOOKER_USERNAME";
    private static final String PASSWORD_VARIABLE = "RESTFUL_BOOKER_PASSWORD";

    private static final String ORIGINAL_LASTNAME = "Elroia";
    private static final String UPDATED_LASTNAME = "Eloria";

    /** The approved update: only lastname, as the JSON string "Eloria". */
    private static final String PATCH_BODY = "{\"lastname\":\"Eloria\"}";

    /** Business fields other than lastname; none of them may appear in the PATCH body. */
    private static final List<String> NON_PATCHED_FIELDS = List.of(
            "firstname", "totalprice", "depositpaid", "bookingdates", "checkin", "checkout", "additionalneeds");

    private static final String PRECONDITION_CONTEXT = SCENARIO_ID + " [Precondition - fixtures]: ";
    private static final String CREDENTIALS_CONTEXT = SCENARIO_ID + " [Precondition - credentials]: ";

    private static final String STAGE_1 = "Stage 1 - POST /auth request";
    private static final String STAGE_2 = "Stage 2 - POST /auth response";
    private static final String STAGE_3 = "Stage 3 - POST /booking request";
    private static final String STAGE_4 = "Stage 4 - POST /booking response";

    private static final String SEARCH = "GET /booking ";
    private static final String ORIGINAL_BEFORE = SEARCH + "original-name search before update";
    private static final String UPDATED_BEFORE = SEARCH + "updated-name search before update";
    private static final String UPDATED_AFTER = SEARCH + "updated-name search after update";
    private static final String ORIGINAL_AFTER = SEARCH + "original-name search after update";

    @Test(description = "API-006 - Verify booking search consistency after a last-name update")
    public void verifyBookingSearchConsistencyAfterLastNameUpdate() {
        // One marker per invocation, generated locally before any request; shared by both states.
        String runMarker = UUID.randomUUID().toString();

        // State 1 - original: literal creation request body and, defined separately, its expected values.
        String originalRequestBody = """
                {
                  "firstname": "Lia-%s",
                  "lastname": "Elroia",
                  "totalprice": 475,
                  "depositpaid": true,
                  "bookingdates": {
                    "checkin": "2027-03-10",
                    "checkout": "2027-03-15"
                  },
                  "additionalneeds": "Breakfast-%s"
                }
                """.formatted(runMarker, runMarker);
        BookingFixture original = new BookingFixture(
                originalRequestBody,
                "Lia-" + runMarker,          // firstname
                "Elroia",                    // lastname
                new BigDecimal("475"),       // totalprice
                true,                        // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        // State 2 - after the last-name correction: the exact PATCH body and all seven expected values.
        BookingFixture updated = new BookingFixture(
                "{\"lastname\":\"Eloria\"}", // PATCH request body
                "Lia-" + runMarker,          // firstname
                "Eloria",                    // lastname
                new BigDecimal("475"),       // totalprice
                true,                        // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        verifyFixturePreconditions(runMarker, original, updated);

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

        // Baseline - Stages 3-10: create, verify the persisted record, then search under both names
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

            stage = "Stage 7 - " + ORIGINAL_BEFORE + " request";
            Response originalBefore = BookingApiSupport.searchBookings(original.firstname(), original.lastname());
            stage = "Stage 8 - " + ORIGINAL_BEFORE + " response";
            verifySearchMembership(baseline, stage, bookingId, 1, originalBefore);

            stage = "Stage 9 - " + UPDATED_BEFORE + " request";
            Response updatedBefore = BookingApiSupport.searchBookings(original.firstname(), updated.lastname());
            stage = "Stage 10 - " + UPDATED_BEFORE + " response";
            verifySearchMembership(baseline, stage, bookingId, 0, updatedBefore);
        } catch (AssertionError | Exception hardFailure) {
            // Exception also covers checked I/O exceptions (e.g. ConnectException) that REST Assured can propagate.
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, baseline);
        }

        // Gate: any baseline failure stops the test here, so the PATCH is never sent for an unverified booking.
        baseline.assertAll();

        String patchName = "PATCH /booking/" + bookingId;
        String getName = "GET /booking/" + bookingId;

        // After update - Stages 11-18: correct only lastname, verify the record, then repeat both searches
        SoftAssert afterUpdate = new SoftAssert();
        stage = "Stage 11 - " + patchName + " last-name update request";
        try {
            Response patched = BookingApiSupport.patchBooking(bookingId, token, updated.requestBody());
            stage = "Stage 12 - " + patchName + " last-name update response";
            verifyPatchResponse(afterUpdate, stage, updated, patched);

            stage = "Stage 13 - " + getName + " updated request";
            Response persisted = BookingApiSupport.retrieveBooking(bookingId);
            stage = "Stage 14 - " + getName + " updated response";
            verifyRootBooking(afterUpdate, stage, updated, persisted);

            stage = "Stage 15 - " + UPDATED_AFTER + " request";
            Response updatedAfter = BookingApiSupport.searchBookings(updated.firstname(), updated.lastname());
            stage = "Stage 16 - " + UPDATED_AFTER + " response";
            verifySearchMembership(afterUpdate, stage, bookingId, 1, updatedAfter);

            stage = "Stage 17 - " + ORIGINAL_AFTER + " request";
            Response originalAfter = BookingApiSupport.searchBookings(updated.firstname(), original.lastname());
            stage = "Stage 18 - " + ORIGINAL_AFTER + " response";
            verifySearchMembership(afterUpdate, stage, bookingId, 0, originalAfter);
        } catch (AssertionError | Exception hardFailure) {
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, afterUpdate);
        }

        afterUpdate.assertAll();
    }

    /**
     * Hard preconditions checked before any request: the intended distinct last names, neither containing the
     * other in any letter case, only lastname changing between the states, the run marker in firstname and
     * additionalneeds of both states, the creation body requesting the original name with the marker exactly twice
     * in its intended places, and the exact single-field lastname PATCH. No message contains a complete request body.
     */
    private static void verifyFixturePreconditions(String runMarker, BookingFixture original, BookingFixture updated) {
        String c = PRECONDITION_CONTEXT;

        // 1. The intended distinct last names
        Assert.assertEquals(original.lastname(), ORIGINAL_LASTNAME, c + "State 1 expected lastname must be Elroia");
        Assert.assertEquals(updated.lastname(), UPDATED_LASTNAME, c + "State 2 expected lastname must be Eloria");
        Assert.assertNotEquals(updated.lastname(), original.lastname(),
                c + "expected lastname must differ between State 1 and State 2");

        // 2. Neither last name contains the other, also ignoring letter case
        String originalLower = original.lastname().toLowerCase(Locale.ROOT);
        String updatedLower = updated.lastname().toLowerCase(Locale.ROOT);
        Assert.assertFalse(originalLower.contains(updatedLower) || updatedLower.contains(originalLower),
                c + "neither expected lastname may contain the other, ignoring letter case");

        // 3-4. Only lastname changes; the other six business fields are identical in both states
        String same = " must be identical in State 1 and State 2";
        Assert.assertEquals(updated.firstname(), original.firstname(), c + "expected firstname" + same);
        Assert.assertTrue(updated.totalPrice().compareTo(original.totalPrice()) == 0,
                c + "expected totalprice" + same + " but is " + original.totalPrice().toPlainString()
                        + " (State 1) and " + updated.totalPrice().toPlainString() + " (State 2)");
        Assert.assertEquals(updated.depositPaid(), original.depositPaid(), c + "expected depositpaid" + same);
        Assert.assertEquals(updated.checkin(), original.checkin(), c + "expected bookingdates.checkin" + same);
        Assert.assertEquals(updated.checkout(), original.checkout(), c + "expected bookingdates.checkout" + same);
        Assert.assertEquals(updated.additionalNeeds(), original.additionalNeeds(), c + "expected additionalneeds" + same);

        // 5. The invocation marker in firstname and additionalneeds of both states
        String expectedFirstname = "Lia-" + runMarker;
        String expectedNeeds = "Breakfast-" + runMarker;
        Assert.assertEquals(original.firstname(), expectedFirstname,
                c + "State 1 expected firstname must carry the run marker");
        Assert.assertEquals(updated.firstname(), expectedFirstname,
                c + "State 2 expected firstname must carry the run marker");
        Assert.assertEquals(original.additionalNeeds(), expectedNeeds,
                c + "State 1 expected additionalneeds must carry the run marker");
        Assert.assertEquals(updated.additionalNeeds(), expectedNeeds,
                c + "State 2 expected additionalneeds must carry the run marker");

        // 6-7. The creation body: the original name, and the marker exactly twice, in its two intended places
        String body = original.requestBody();
        Assert.assertTrue(occursOnce(body, "\"firstname\": \"" + expectedFirstname + "\""),
                c + "POST request body must contain the marked firstname exactly once");
        Assert.assertTrue(occursOnce(body, "\"lastname\": \"" + ORIGINAL_LASTNAME + "\""),
                c + "POST request body must contain the original lastname Elroia exactly once");
        Assert.assertFalse(body.contains(UPDATED_LASTNAME),
                c + "POST request body must not contain the updated lastname Eloria");
        Assert.assertTrue(occursOnce(body, "\"additionalneeds\": \"" + expectedNeeds + "\""),
                c + "POST request body must contain the marked additionalneeds exactly once");
        Assert.assertTrue(occurrences(body, runMarker) == 2,
                c + "the run marker must occur exactly twice in the POST request body");

        // 8. The exact approved PATCH body
        Assert.assertTrue(PATCH_BODY.equals(updated.requestBody()),
                c + "PATCH request body must match the approved single-field lastname update (body not shown)");

        // 9. One field: lastname, as the JSON string Eloria
        Object patchRoot = JsonPath.from(updated.requestBody()).get("$");
        Assert.assertTrue(patchRoot instanceof Map<?, ?> patchFields
                        && patchFields.size() == 1
                        && UPDATED_LASTNAME.equals(patchFields.get("lastname")),
                c + "PATCH request body must be a JSON object whose only field is lastname"
                        + " with the JSON string Eloria");

        // 10. No other business field and no run marker in the PATCH body
        for (String field : NON_PATCHED_FIELDS) {
            Assert.assertFalse(updated.requestBody().contains(field),
                    c + "PATCH request body must not contain " + field);
        }
        Assert.assertFalse(updated.requestBody().contains(runMarker),
                c + "PATCH request body must not contain the run marker");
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

    /**
     * Verifies a GET /booking search response: the array structure and every element are hard checks; the number
     * of occurrences of the booking ID is a soft check. The array length, its order and other IDs are not checked.
     */
    private static void verifySearchMembership(SoftAssert softly, String stageName, long bookingId,
                                               int expectedOccurrences, Response response) {
        String context = SCENARIO_ID + " [" + stageName + "]: ";
        List<?> results = BookingApiSupport.requireJsonArrayResponse(context, response);
        int found = BookingApiSupport.countBookingIdOccurrences(context, results, bookingId);
        if (found != expectedOccurrences) {
            softly.fail(context + "booking " + bookingId + " expected " + describeCount(expectedOccurrences)
                    + " but found " + found);
        }
    }

    private static String describeCount(int count) {
        return count + (count == 1 ? " occurrence" : " occurrences");
    }

    private static boolean occursOnce(String text, String token) {
        return occurrences(text, token) == 1;
    }

    private static int occurrences(String text, String token) {
        int count = 0;
        for (int index = text.indexOf(token); index >= 0; index = text.indexOf(token, index + token.length())) {
            count++;
        }
        return count;
    }
}
