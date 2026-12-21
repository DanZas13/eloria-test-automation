package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class FlightSearchRouteModificationTest extends BaseTest {
    @Test(description = "AV-010 - Verify route information updates across consecutive searches")
    public void verifyFlightSearchRouteModification() {
        FlightSearchPage search = new FlightSearchPage(driver);

        searchAndVerify(search, 1, "Boston", "London");
        searchAndVerify(search, 2, "Boston", "New York");
        searchAndVerify(search, 3, "Mexico City", "New York");
    }

    private void searchAndVerify(FlightSearchPage search, int stage, String departure, String destination) {
        String context = "AV-010 [stage " + stage + ", " + departure + " to " + destination + "]: ";

        search.open();
        search.selectDeparture(departure);
        search.selectDestination(destination);
        FlightResultsPage results = search.findFlights();

        assertText(context, "Route heading", "Flights from " + departure + " to " + destination + ":",
                results.getRouteHeading().strip());
        assertText(context, "Departure column", "Departs: " + departure, results.getDepartureHeader().strip());
        assertText(context, "Arrival column", "Arrives: " + destination, results.getArrivalHeader().strip());

        List<Flight> flights = results.getDisplayedFlights();
        Assert.assertFalse(flights.isEmpty(), context + "Expected at least one displayed flight");

        boolean selectableFound = flights.stream()
                .anyMatch(flight -> !flight.flightNumber().isBlank()
                        && flight.selectionButtonVisible()
                        && flight.selectionButtonEnabled());
        Assert.assertTrue(selectableFound, context + "No displayed flight among " + flights.size()
                + " has a non-blank number and a visible, enabled selection button");
    }

    private void assertText(String context, String field, String expected, String actual) {
        Assert.assertEquals(actual, expected,
                context + field + " expected '" + expected + "' but found '" + actual + "'");
    }
}
