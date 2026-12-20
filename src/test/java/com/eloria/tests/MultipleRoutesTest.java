package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

public class MultipleRoutesTest extends BaseTest {
    @DataProvider(name = "routes", parallel = false)
    public Object[][] routes() {
        return new Object[][] {
                {"Boston", "New York"},
                {"Mexico City", "London"},
                {"Mexico City", "New York"}
        };
    }

    @Test(dataProvider = "routes", description = "AV-005 - Verify flight search across multiple routes")
    public void verifyFlightSearchForRoute(String departure, String destination) {
        String context = "AV-005 [" + departure + " to " + destination + "]: ";

        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture(departure);
        search.selectDestination(destination);
        FlightResultsPage results = search.findFlights();

        Assert.assertEquals(results.getRouteHeading().strip(),
                "Flights from " + departure + " to " + destination + ":", context + "Route heading");
        Assert.assertEquals(results.getDepartureHeader().strip(),
                "Departs: " + departure, context + "Departure column");
        Assert.assertEquals(results.getArrivalHeader().strip(),
                "Arrives: " + destination, context + "Arrival column");

        List<Flight> flights = results.getDisplayedFlights();
        Assert.assertFalse(flights.isEmpty(), context + "Expected at least one displayed flight");

        List<Flight> selectable = flights.stream()
                .filter(flight -> !flight.flightNumber().isBlank())
                .filter(Flight::selectionButtonVisible)
                .filter(Flight::selectionButtonEnabled)
                .toList();
        Assert.assertFalse(selectable.isEmpty(),
                context + "No displayed flight has a non-empty number and a visible, enabled selection button");
    }
}
