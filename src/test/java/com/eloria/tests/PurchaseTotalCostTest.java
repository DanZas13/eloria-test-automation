package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

public class PurchaseTotalCostTest extends BaseTest {
    @Test(description = "AV-003 - Verify purchase page total cost")
    public void verifyPurchasePageTotalCost() {
        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture("Boston");
        search.selectDestination("London");
        FlightResultsPage results = search.findFlights();

        List<Flight> selectable = results.getDisplayedFlights().stream()
                .filter(flight -> !flight.flightNumber().isBlank())
                .filter(Flight::selectionButtonVisible)
                .filter(Flight::selectionButtonEnabled)
                .toList();
        Assert.assertFalse(selectable.isEmpty(), "AV-003: No selectable Boston-to-London flight");

        String flightNumber = selectable.getFirst().flightNumber().strip();
        PurchasePage purchase = results.chooseFlightByNumber(flightNumber);

        BigDecimal price = parseAmount("Price", purchase.getPriceText());
        BigDecimal feesAndTaxes = parseAmount("Arbitrary Fees and Taxes", purchase.getFeesAndTaxesText());
        BigDecimal displayedTotal = parseAmount("Total Cost", purchase.getTotalCostText());

        Assert.assertTrue(price.signum() > 0, "AV-003: Expected a positive price, found " + price);
        Assert.assertTrue(displayedTotal.signum() > 0,
                "AV-003: Expected a positive total cost, found " + displayedTotal);

        BigDecimal expectedTotal = price.add(feesAndTaxes);
        Assert.assertTrue(displayedTotal.compareTo(expectedTotal) == 0,
                "AV-003: Price " + price + " + fees and taxes " + feesAndTaxes
                        + " gives a calculated total of " + expectedTotal
                        + ", but the displayed total was " + displayedTotal);
    }

    private BigDecimal parseAmount(String label, String text) {
        Assert.assertTrue(text.matches("[0-9]+(?:\\.[0-9]{1,2})?"),
                "AV-003: Expected a non-negative amount with at most two decimal places for "
                        + label + ", found '" + text + "'");
        return new BigDecimal(text);
    }
}
