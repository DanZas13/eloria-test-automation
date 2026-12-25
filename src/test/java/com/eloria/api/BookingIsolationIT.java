package com.eloria.api;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * API-002 - Booking isolation and data integrity verification.
 * Creates two synthetic bookings that differ only in totalprice, then retrieves them in reverse order
 * and verifies every response against its own fixture. Detects a second booking overwriting the first,
 * an ID collision, and retrieval by ID returning another booking's data.
 * Expected values never come from a server response; only booking IDs are taken from the server,
 * for addressing the GET requests and for the identity check.
 */
public class BookingIsolationIT {
    private static final String SCENARIO_ID = "API-002";
    private static final String BOOKING_A = "Booking A";
    private static final String BOOKING_B = "Booking B";

    private static final String PRICE_TOKEN_A = "\"totalprice\": 475,";
    private static final String PRICE_TOKEN_B = "\"totalprice\": 575,";

    private static final String PRECONDITION_CONTEXT = SCENARIO_ID + " [Precondition - fixtures]: ";
    private static final String IDENTITY_STAGE = "Stage 5 - booking identity check";

    @Test(description = "API-002 - Verify booking isolation and data integrity")
    public void verifyBookingIsolationAndDataIntegrity() {
        // One marker per invocation, generated locally before any request; shared by both bookings.
        String runMarker = UUID.randomUUID().toString();

        // Booking A: original request body and, defined separately, its expected values.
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
                  "additionalneeds": "Breakfast-%s"
                }
                """.formatted(runMarker);
        BookingFixture bookingA = new BookingFixture(
                requestBodyA,
                "Lia",                       // firstname
                "Eloria",                    // lastname
                new BigDecimal("475"),       // totalprice
                true,                        // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        // Booking B: independent literal request body and expected values; differs from A only in totalprice.
        String requestBodyB = """
                {
                  "firstname": "Lia",
                  "lastname": "Eloria",
                  "totalprice": 575,
                  "depositpaid": true,
                  "bookingdates": {
                    "checkin": "2027-03-10",
                    "checkout": "2027-03-15"
                  },
                  "additionalneeds": "Breakfast-%s"
                }
                """.formatted(runMarker);
        BookingFixture bookingB = new BookingFixture(
                requestBodyB,
                "Lia",                       // firstname
                "Eloria",                    // lastname
                new BigDecimal("575"),       // totalprice
                true,                        // depositpaid
                "2027-03-10",                // bookingdates.checkin
                "2027-03-15",                // bookingdates.checkout
                "Breakfast-" + runMarker);   // additionalneeds

        verifyFixturePreconditions(runMarker, bookingA, bookingB);

        SoftAssert softly = new SoftAssert();
        String stage = BOOKING_A + " - Stage 1 - POST /booking request";
        try {
            // Stages 1-2 - create Booking A, verify its creation response, capture ID-A
            Response createdA = BookingApiSupport.createBooking(bookingA);
            stage = BOOKING_A + " - Stage 2 - POST /booking response";
            long bookingIdA = verifyCreationResponse(softly, BOOKING_A, "Stage 2 - POST /booking response",
                    bookingA, createdA);

            // Stages 3-4 - create Booking B, verify its creation response, capture ID-B
            stage = BOOKING_B + " - Stage 3 - POST /booking request";
            Response createdB = BookingApiSupport.createBooking(bookingB);
            stage = BOOKING_B + " - Stage 4 - POST /booking response";
            long bookingIdB = verifyCreationResponse(softly, BOOKING_B, "Stage 4 - POST /booking response",
                    bookingB, createdB);

            // Stage 5 - both IDs positive and distinct
            stage = IDENTITY_STAGE;
            String identityContext = SCENARIO_ID + " [" + IDENTITY_STAGE + "]: ";
            Assert.assertTrue(bookingIdA > 0 && bookingIdB > 0,
                    identityContext + "booking IDs expected positive but found " + BOOKING_A + " bookingid "
                            + bookingIdA + ", " + BOOKING_B + " bookingid " + bookingIdB);
            Assert.assertTrue(bookingIdA != bookingIdB,
                    identityContext + "booking ID collision: " + BOOKING_A + " bookingid " + bookingIdA
                            + " and " + BOOKING_B + " bookingid " + bookingIdB + " expected distinct but are equal");

            // Stages 6-7 - retrieve Booking B first (reverse order) and verify against Fixture B
            String retrieveStageB = "GET /booking/" + bookingIdB;
            stage = BOOKING_B + " - Stage 6 - " + retrieveStageB + " request";
            Response retrievedB = BookingApiSupport.retrieveBooking(bookingIdB);
            stage = BOOKING_B + " - Stage 7 - " + retrieveStageB + " response";
            verifyRetrievalResponse(softly, BOOKING_B, "Stage 7 - " + retrieveStageB + " response",
                    bookingB, retrievedB);

            // Stages 8-9 - retrieve Booking A last and verify against Fixture A
            String retrieveStageA = "GET /booking/" + bookingIdA;
            stage = BOOKING_A + " - Stage 8 - " + retrieveStageA + " request";
            Response retrievedA = BookingApiSupport.retrieveBooking(bookingIdA);
            stage = BOOKING_A + " - Stage 9 - " + retrieveStageA + " response";
            verifyRetrievalResponse(softly, BOOKING_A, "Stage 9 - " + retrieveStageA + " response",
                    bookingA, retrievedA);
        } catch (AssertionError | Exception hardFailure) {
            // Exception also covers checked I/O exceptions (e.g. ConnectException) that REST Assured can propagate.
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, softly);
        }

        softly.assertAll();
    }

    /**
     * Hard preconditions checked before any request: intended prices, identical non-price expectations,
     * the shared run marker in both request bodies, and request bodies that differ only in totalprice.
     */
    private static void verifyFixturePreconditions(String runMarker, BookingFixture bookingA, BookingFixture bookingB) {
        String c = PRECONDITION_CONTEXT;

        // Intended prices, compared exactly (no floating point)
        Assert.assertTrue(bookingA.totalPrice().compareTo(new BigDecimal("475")) == 0,
                c + BOOKING_A + " expected totalprice must be exactly 475 but is "
                        + bookingA.totalPrice().toPlainString());
        Assert.assertTrue(bookingB.totalPrice().compareTo(new BigDecimal("575")) == 0,
                c + BOOKING_B + " expected totalprice must be exactly 575 but is "
                        + bookingB.totalPrice().toPlainString());

        // All six non-price expected fields identical
        Assert.assertEquals(bookingB.firstname(), bookingA.firstname(), c + "expected firstname must be identical");
        Assert.assertEquals(bookingB.lastname(), bookingA.lastname(), c + "expected lastname must be identical");
        Assert.assertEquals(bookingB.depositPaid(), bookingA.depositPaid(), c + "expected depositpaid must be identical");
        Assert.assertEquals(bookingB.checkin(), bookingA.checkin(), c + "expected bookingdates.checkin must be identical");
        Assert.assertEquals(bookingB.checkout(), bookingA.checkout(), c + "expected bookingdates.checkout must be identical");
        Assert.assertEquals(bookingB.additionalNeeds(), bookingA.additionalNeeds(),
                c + "expected additionalneeds must be identical");

        // Shared run marker present exactly once in both request bodies and in the expected value
        String markerToken = "\"additionalneeds\": \"Breakfast-" + runMarker + "\"";
        Assert.assertTrue(occursOnce(bookingA.requestBody(), markerToken),
                c + BOOKING_A + " request body must contain the run marker in additionalneeds exactly once");
        Assert.assertTrue(occursOnce(bookingB.requestBody(), markerToken),
                c + BOOKING_B + " request body must contain the run marker in additionalneeds exactly once");
        Assert.assertTrue(occursOnce(bookingA.requestBody(), runMarker) && occursOnce(bookingB.requestBody(), runMarker),
                c + "the run marker must occur exactly once in each request body");
        Assert.assertEquals(bookingA.additionalNeeds(), "Breakfast-" + runMarker,
                c + "expected additionalneeds must carry the run marker");

        // Request bodies differ only in totalprice
        Assert.assertTrue(occursOnce(bookingA.requestBody(), PRICE_TOKEN_A),
                c + BOOKING_A + " request body must contain " + PRICE_TOKEN_A + " exactly once");
        Assert.assertTrue(occursOnce(bookingB.requestBody(), PRICE_TOKEN_B),
                c + BOOKING_B + " request body must contain " + PRICE_TOKEN_B + " exactly once");
        Assert.assertTrue(bookingA.requestBody().replace(PRICE_TOKEN_A, PRICE_TOKEN_B).equals(bookingB.requestBody()),
                c + "request bodies must differ only in totalprice (bodies not shown)");
    }

    /** Verifies a POST /booking response: structure, positive bookingid, nested booking object against the fixture. */
    private static long verifyCreationResponse(SoftAssert softly, String bookingLabel, String stageName,
                                               BookingFixture expected, Response created) {
        String context = SCENARIO_ID + " [" + bookingLabel + " - " + stageName + "]: ";
        Map<?, ?> root = BookingApiSupport.requireJsonObjectResponse(context, created);
        long bookingId = BookingApiSupport.requirePositiveBookingId(context, root);
        String idContext = SCENARIO_ID + " [" + bookingLabel + " - " + stageName + ", bookingid " + bookingId + "]: ";
        Map<?, ?> booking = BookingApiSupport.requireObjectField(idContext, root, "booking");
        BookingApiSupport.verifyBookingFields(softly, idContext, expected, booking);
        return bookingId;
    }

    /** Verifies a GET /booking/{id} response: structure, root-level booking object against the fixture. */
    private static void verifyRetrievalResponse(SoftAssert softly, String bookingLabel, String stageName,
                                                BookingFixture expected, Response retrieved) {
        String context = SCENARIO_ID + " [" + bookingLabel + " - " + stageName + "]: ";
        Map<?, ?> booking = BookingApiSupport.requireJsonObjectResponse(context, retrieved);
        BookingApiSupport.verifyBookingFields(softly, context, expected, booking);
    }

    private static boolean occursOnce(String text, String token) {
        int first = text.indexOf(token);
        return first >= 0 && first == text.lastIndexOf(token);
    }
}
