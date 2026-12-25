package com.eloria.api;

import io.restassured.response.Response;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.Map;

/**
 * API-001 - Booking API response and data integrity verification.
 * Creates one synthetic booking and verifies both the creation response and the persisted record
 * against the original fixture below. Expected values never come from either server response.
 */
public class BookingIntegrityIT {
    private static final String SCENARIO_ID = "API-001";

    /** Original test fixture: the single source of truth for the request and all expectations. */
    private static final String REQUEST_BODY = """
            {
              "firstname": "Lia",
              "lastname": "Eloria",
              "totalprice": 475,
              "depositpaid": true,
              "bookingdates": {
                "checkin": "2027-03-10",
                "checkout": "2027-03-15"
              },
              "additionalneeds": "Breakfast"
            }
            """;

    private static final BookingFixture FIXTURE = new BookingFixture(
            REQUEST_BODY,
            "Lia",                    // firstname
            "Eloria",                 // lastname
            new BigDecimal("475"),    // totalprice
            true,                     // depositpaid
            "2027-03-10",             // bookingdates.checkin
            "2027-03-15",             // bookingdates.checkout
            "Breakfast");             // additionalneeds

    private static final String STAGE_1 = "Stage 1 - POST /booking request";
    private static final String STAGE_2 = "Stage 2 - POST /booking response";
    private static final String STAGE_3 = "Stage 3 - GET /booking/{id} request";
    private static final String STAGE_4 = "Stage 4 - GET /booking/{id} response";

    @Test(description = "API-001 - Verify booking creation response and persisted data integrity")
    public void verifyBookingResponseAndDataIntegrity() {
        SoftAssert softly = new SoftAssert();
        String stage = STAGE_1;
        try {
            // Stage 1 - create booking
            Response created = BookingApiSupport.createBooking(FIXTURE);

            // Stage 2 - verify creation response
            stage = STAGE_2;
            String createContext = SCENARIO_ID + " [" + STAGE_2 + "]: ";
            Map<?, ?> createRoot = BookingApiSupport.requireJsonObjectResponse(createContext, created);
            long bookingId = BookingApiSupport.requirePositiveBookingId(createContext, createRoot);
            Map<?, ?> createdBooking = BookingApiSupport.requireObjectField(createContext, createRoot, "booking");
            BookingApiSupport.verifyBookingFields(softly, createContext, FIXTURE, createdBooking);

            // Stage 3 - retrieve booking
            stage = STAGE_3;
            Response retrieved = BookingApiSupport.retrieveBooking(bookingId);

            // Stage 4 - verify persisted data (fields at root level, no "booking" wrapper)
            stage = STAGE_4;
            String retrieveContext = SCENARIO_ID + " [Stage 4 - GET /booking/" + bookingId + " response]: ";
            Map<?, ?> persistedBooking = BookingApiSupport.requireJsonObjectResponse(retrieveContext, retrieved);
            BookingApiSupport.verifyBookingFields(softly, retrieveContext, FIXTURE, persistedBooking);
        } catch (AssertionError | Exception hardFailure) {
            // Exception also covers checked I/O exceptions (e.g. ConnectException) that REST Assured can propagate.
            throw BookingApiSupport.withRecordedFieldFailures(SCENARIO_ID, stage, hardFailure, softly);
        }

        softly.assertAll();
    }
}
