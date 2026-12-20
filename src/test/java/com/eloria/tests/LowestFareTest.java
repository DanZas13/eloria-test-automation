package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class LowestFareTest extends BaseTest {
    @Test(description = "AV-007 - Verify selection of the lowest fare from Boston to London")
    public void verifyLowestFareSelection() {
        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture("Boston");
        search.selectDestination("London");
        FlightResultsPage results = search.findFlights();

        List<Flight> flights = results.getDisplayedFlights();
        Assert.assertFalse(flights.isEmpty(), "AV-007: Expected at least one flight from Boston to London");

        List<BigDecimal> prices = new ArrayList<>();
        for (int i = 0; i < flights.size(); i++) {
            prices.add(parsePrice(flights.get(i), i + 1));
        }

        BigDecimal lowest = prices.getFirst();
        for (BigDecimal price : prices) {
            if (price.compareTo(lowest) < 0) {
                lowest = price;
            }
        }

        Flight selected = null;
        List<String> lowestFareRows = new ArrayList<>();
        for (int i = 0; i < flights.size(); i++) {
            Flight flight = flights.get(i);
            if (prices.get(i).compareTo(lowest) != 0) {
                continue;
            }
            lowestFareRows.add("row " + (i + 1) + " flight '" + flight.flightNumber() + "' button visible="
                    + flight.selectionButtonVisible() + " enabled=" + flight.selectionButtonEnabled());
            if (selected == null && isEligible(flight, flights)) {
                selected = flight;
            }
        }

        Assert.assertNotNull(selected, "AV-007: No selectable flight at the lowest fare $" + lowest
                + " among " + flights.size() + " displayed flights; lowest-fare rows: " + lowestFareRows);

        String flightNumber = selected.flightNumber().strip();
        PurchasePage purchase = results.chooseFlightByNumber(flightNumber);

        String context = "AV-007: Flight " + flightNumber + " at lowest fare $" + lowest + " - ";
        Assert.assertEquals(purchase.getCurrentUrl(), "https://blazedemo.com/purchase.php",
                context + "unexpected purchase page URL");
        Assert.assertTrue(purchase.isPurchaseFormDisplayed(), context + "purchase form is not displayed");
    }

    private BigDecimal parsePrice(Flight flight, int rowNumber) {
        String context = "AV-007: Flight row " + rowNumber + " (flight '" + flight.flightNumber() + "') - ";
        String price = flight.priceText().strip();
        Assert.assertTrue(price.matches("\\$[0-9]+(?:\\.[0-9]{1,2})?"),
                context + "invalid price format '" + flight.priceText() + "'");
        BigDecimal amount = new BigDecimal(price.substring(1));
        Assert.assertTrue(amount.compareTo(BigDecimal.ZERO) > 0,
                context + "expected a positive price, found '" + flight.priceText() + "'");
        return amount;
    }

    private boolean isEligible(Flight flight, List<Flight> flights) {
        String number = flight.flightNumber().strip();
        if (number.isEmpty() || !flight.selectionButtonVisible() || !flight.selectionButtonEnabled()) {
            return false;
        }
        long occurrences = flights.stream()
                .filter(other -> number.equals(other.flightNumber().strip()))
                .count();
        return occurrences == 1;
    }
}
