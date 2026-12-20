package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.regex.Pattern;

public class FlightScheduleTest extends BaseTest {
    private static final Pattern TIME_FORMAT = Pattern.compile("(?:0?[1-9]|1[0-2]):[0-5][0-9] (?:AM|PM)");

    @Test(description = "AV-006 - Verify flight schedule time formats from Boston to London")
    public void verifyFlightScheduleTimes() {
        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture("Boston");
        search.selectDestination("London");
        FlightResultsPage results = search.findFlights();

        List<Flight> flights = results.getDisplayedFlights();
        Assert.assertFalse(flights.isEmpty(), "AV-006: Expected at least one flight from Boston to London");

        SoftAssert softly = new SoftAssert();
        for (int i = 0; i < flights.size(); i++) {
            Flight flight = flights.get(i);
            verifyTime(softly, i + 1, flight.flightNumber(), "Departure time", flight.departureTime());
            verifyTime(softly, i + 1, flight.flightNumber(), "Arrival time", flight.arrivalTime());
        }
        softly.assertAll();
    }

    private void verifyTime(SoftAssert softly, int rowNumber, String flightNumber, String field, String value) {
        String context = "AV-006: Row " + rowNumber + ", flight '" + flightNumber + "' - " + field
                + " actual value '" + value + "'";
        if (value == null || value.isBlank()) {
            softly.fail(context + " is null or blank");
            return;
        }
        softly.assertTrue(TIME_FORMAT.matcher(value.strip()).matches(),
                context + " does not match the expected h:mm AM/PM format");
    }
}
