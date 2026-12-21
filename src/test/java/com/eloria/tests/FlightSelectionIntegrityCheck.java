package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AV-009 - Known-defect check for BD-001. Excluded from the default Surefire run by its
 * class name; run explicitly with -Dtest=FlightSelectionIntegrityCheck.
 */
public class FlightSelectionIntegrityCheck extends BaseTest {
    private static final Pattern RESULTS_PRICE = Pattern.compile("\\$([0-9]+(?:\\.[0-9]{1,2})?)");
    private static final Pattern SUMMARY_PRICE = Pattern.compile("[0-9]+(?:\\.[0-9]{1,2})?");
    private static final Pattern SUMMARY_FLIGHT_NUMBER = Pattern.compile("[A-Za-z]*([0-9]+)");

    @DataProvider(name = "flights", parallel = false)
    public Object[][] flights() {
        return new Object[][] {{"43"}, {"9696"}};
    }

    @Test(groups = "known-defect", dataProvider = "flights",
            description = "AV-009 - Verify purchase summary matches the selected flight (BD-001)")
    public void verifySelectedFlightMatchesPurchaseSummary(String flightNumber) {
        String context = "AV-009 / BD-001 [flight " + flightNumber + ", Boston to London]: ";

        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture("Boston");
        search.selectDestination("London");
        FlightResultsPage results = search.findFlights();

        List<Flight> eligible = results.getDisplayedFlights().stream()
                .filter(flight -> flightNumber.equals(flight.flightNumber().strip()))
                .filter(Flight::selectionButtonVisible)
                .filter(Flight::selectionButtonEnabled)
                .toList();
        Assert.assertEquals(eligible.size(), 1, context + "expected exactly one eligible matching flight");

        Flight selected = eligible.getFirst();
        String expectedAirline = selected.airline().strip();
        Assert.assertFalse(expectedAirline.isEmpty(), context + "selected row has a blank airline");
        Matcher resultsPrice = RESULTS_PRICE.matcher(selected.priceText().strip());
        Assert.assertTrue(resultsPrice.matches(),
                context + "selected row has a malformed price '" + selected.priceText() + "'");
        BigDecimal expectedFare = new BigDecimal(resultsPrice.group(1));

        PurchasePage purchase = results.chooseFlightByNumber(flightNumber);

        String route = purchase.getSummaryRouteText();
        String diagnostics = " (summary route: '" + route + "')";
        SoftAssert softly = new SoftAssert();

        String actualAirline = purchase.getSummaryAirlineText();
        softly.assertEquals(actualAirline, expectedAirline,
                context + "Airline expected '" + expectedAirline + "' but found '" + actualAirline + "'" + diagnostics);

        String actualNumber = purchase.getSummaryFlightNumberText();
        Matcher numberMatcher = SUMMARY_FLIGHT_NUMBER.matcher(actualNumber);
        if (numberMatcher.matches()) {
            softly.assertEquals(numberMatcher.group(1), flightNumber,
                    context + "Flight Number expected '" + flightNumber + "' (optional alphabetic prefix) but found '"
                            + actualNumber + "'" + diagnostics);
        } else {
            softly.fail(context + "Flight Number expected '" + flightNumber + "' but found malformed value '"
                    + actualNumber + "'" + diagnostics);
        }

        String actualFareText = purchase.getPriceText();
        if (SUMMARY_PRICE.matcher(actualFareText).matches()) {
            BigDecimal actualFare = new BigDecimal(actualFareText);
            softly.assertTrue(actualFare.compareTo(expectedFare) == 0,
                    context + "Base fare expected '" + expectedFare + "' but found '" + actualFare + "'" + diagnostics);
        } else {
            softly.fail(context + "Base fare expected '" + expectedFare + "' but found malformed value '"
                    + actualFareText + "'" + diagnostics);
        }

        softly.assertAll();
    }
}
