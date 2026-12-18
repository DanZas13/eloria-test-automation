package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

public class FlightSearchTest extends BaseTest {
    @Test(description = "AV-001 - Verify flight search results from Boston to London")
    public void verifyFlightSearchFromBostonToLondon() {
        String departure = "Boston";
        String destination = "London";

        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture(departure);
        search.selectDestination(destination);
        FlightResultsPage results = search.findFlights();

        Assert.assertEquals(results.getRouteHeading().strip(),
                "Flights from " + departure + " to " + destination + ":", "AV-001: Route heading");
        Assert.assertEquals(results.getDepartureHeader().strip(),
                "Departs: " + departure, "AV-001: Departure column");
        Assert.assertEquals(results.getArrivalHeader().strip(),
                "Arrives: " + destination, "AV-001: Arrival column");

        List<Flight> flights = results.getDisplayedFlights();
        Assert.assertFalse(flights.isEmpty(),
                "AV-001: Expected at least one flight from " + departure + " to " + destination);

        for (int i = 0; i < flights.size(); i++) {
            verifyFlight(flights.get(i), i + 1);
        }
    }

    private void verifyFlight(Flight flight, int rowNumber) {
        String context = "AV-001: Flight row " + rowNumber + " - ";
        Assert.assertEquals(flight.cellCount(), 6, context + "unexpected cell count");

        // BlazeDemo displays positive numeric identifiers and dollar prices.
        Assert.assertTrue(flight.flightNumber().strip().matches("0*[1-9][0-9]*"),
                context + "invalid flight number '" + flight.flightNumber() + "'");
        Assert.assertFalse(flight.airline().isBlank(),
                context + "blank airline '" + flight.airline() + "'");

        String price = flight.priceText().strip();
        Assert.assertTrue(price.matches("\\$[0-9]+(?:\\.[0-9]{1,2})?"),
                context + "invalid price format '" + flight.priceText() + "'");
        BigDecimal amount = new BigDecimal(price.substring(1));
        Assert.assertTrue(amount.compareTo(BigDecimal.ZERO) > 0,
                context + "expected a positive price, found '" + flight.priceText() + "'");

        Assert.assertTrue(flight.selectionButtonVisible(),
                context + "Choose This Flight button is missing or hidden");
        Assert.assertTrue(flight.selectionButtonEnabled(),
                context + "Choose This Flight button is disabled");
    }
}
