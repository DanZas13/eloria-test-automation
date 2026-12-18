package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class FlightSelectionTest extends BaseTest {
    @Test(description = "AV-002 - Verify flight selection and purchase page navigation")
    public void verifyFlightSelectionAndPurchasePageNavigation() {
        String departure = "Boston";
        String destination = "London";

        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture(departure);
        search.selectDestination(destination);
        FlightResultsPage results = search.findFlights();

        Assert.assertEquals(results.getRouteHeading().strip(),
                "Flights from " + departure + " to " + destination + ":", "AV-002: Route heading");

        List<Flight> flights = results.getDisplayedFlights();
        Assert.assertFalse(flights.isEmpty(),
                "AV-002: Expected at least one flight from " + departure + " to " + destination);

        List<Flight> selectable = flights.stream()
                .filter(flight -> !flight.flightNumber().isBlank())
                .filter(Flight::selectionButtonVisible)
                .filter(Flight::selectionButtonEnabled)
                .toList();
        Assert.assertFalse(selectable.isEmpty(),
                "AV-002: No numbered flight has a visible, enabled selection button");

        Flight selected = selectable.size() > 1 ? selectable.get(1) : selectable.getFirst();
        String flightNumber = selected.flightNumber().strip();
        PurchasePage purchase = results.chooseFlightByNumber(flightNumber);

        String context = "AV-002: Flight " + flightNumber + " - ";
        Assert.assertEquals(purchase.getCurrentUrl(), "https://blazedemo.com/purchase.php",
                context + "unexpected purchase page URL");
        Assert.assertTrue(purchase.isPassengerNameVisible(), context + "passenger name field is hidden");
        Assert.assertTrue(purchase.isPassengerNameEnabled(), context + "passenger name field is disabled");
        Assert.assertTrue(purchase.isPurchaseButtonVisible(), context + "Purchase Flight button is hidden");
        Assert.assertTrue(purchase.isPurchaseButtonEnabled(), context + "Purchase Flight button is disabled");
    }
}
