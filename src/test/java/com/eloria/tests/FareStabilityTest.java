package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import com.eloria.pages.PurchasePage.PassengerField;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FareStabilityTest extends BaseTest {
    private record FareSnapshot(BigDecimal baseFare, BigDecimal feesAndTaxes, BigDecimal totalCost) {}

    @Test(description = "AV-013 - Verify fare stability during passenger data modification")
    public void verifyFareStabilityDuringPassengerDataModification() {
        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture("Boston");
        search.selectDestination("London");
        FlightResultsPage results = search.findFlights();

        List<Flight> flights = results.getDisplayedFlights();
        Map<String, Long> numberCounts = flights.stream()
                .collect(Collectors.groupingBy(flight -> flight.flightNumber().strip(), Collectors.counting()));
        Flight selected = flights.stream()
                .filter(flight -> !flight.flightNumber().isBlank())
                .filter(flight -> numberCounts.get(flight.flightNumber().strip()) == 1)
                .filter(Flight::selectionButtonVisible)
                .filter(Flight::selectionButtonEnabled)
                .findFirst()
                .orElse(null);
        Assert.assertNotNull(selected, "AV-013: No uniquely identifiable selectable Boston-to-London flight");

        String flightNumber = selected.flightNumber().strip();
        PurchasePage purchase = results.chooseFlightByNumber(flightNumber);
        Assert.assertTrue(purchase.isPurchaseFormDisplayed(),
                "AV-013 [flight " + flightNumber + "]: Purchase form is not displayed");

        FareSnapshot baseline = captureFares(purchase, "Baseline");

        SoftAssert softly = new SoftAssert();
        modifyAndVerify(purchase, softly, baseline, "Enter 'Jon Smith'", "Jon Smith");
        modifyAndVerify(purchase, softly, baseline, "Replace with 'John Smith'", "John Smith");
        modifyAndVerify(purchase, softly, baseline, "Clear name", "");
        softly.assertAll();
    }

    private void modifyAndVerify(PurchasePage purchase, SoftAssert softly, FareSnapshot baseline,
                                 String stage, String name) {
        purchase.replacePassengerField(PassengerField.NAME, name);

        String actualName = purchase.getFieldValue(PassengerField.NAME);
        Assert.assertEquals(actualName, name,
                "AV-013 [" + stage + "]: Name field expected '" + name + "' but found '" + actualName + "'");
        Assert.assertFalse(purchase.isFieldFocused(PassengerField.NAME),
                "AV-013 [" + stage + "]: Name field still has focus after modification");

        FareSnapshot current = captureFares(purchase, stage);
        compareAmount(softly, stage, "Price", baseline.baseFare(), current.baseFare());
        compareAmount(softly, stage, "Arbitrary Fees and Taxes", baseline.feesAndTaxes(), current.feesAndTaxes());
        compareAmount(softly, stage, "Total Cost", baseline.totalCost(), current.totalCost());
    }

    private void compareAmount(SoftAssert softly, String stage, String label, BigDecimal expected, BigDecimal actual) {
        softly.assertTrue(actual.compareTo(expected) == 0,
                "AV-013 [" + stage + "]: " + label + " expected " + expected + " but found " + actual);
    }

    private FareSnapshot captureFares(PurchasePage purchase, String stage) {
        return new FareSnapshot(
                parseAmount(stage, "Price", purchase.getPriceText()),
                parseAmount(stage, "Arbitrary Fees and Taxes", purchase.getFeesAndTaxesText()),
                parseAmount(stage, "Total Cost", purchase.getTotalCostText()));
    }

    private BigDecimal parseAmount(String stage, String label, String text) {
        Assert.assertTrue(text.matches("[0-9]+(?:\\.[0-9]{1,2})?"),
                "AV-013 [" + stage + "]: Expected a non-negative amount with at most two decimal places for "
                        + label + ", found '" + text + "'");
        return new BigDecimal(text);
    }
}
