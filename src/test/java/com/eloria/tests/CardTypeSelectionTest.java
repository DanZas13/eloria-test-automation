package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import com.eloria.pages.PurchasePage.CardTypeOption;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CardTypeSelectionTest extends BaseTest {
    private static final Map<String, String> EXPECTED_CARD_TYPES = Map.of(
            "Visa", "visa",
            "American Express", "amex",
            "Diner's Club", "dinersclub");

    @Test(description = "AV-016 - Verify card type selection and data integrity")
    public void verifyCardTypeSelectionAndDataIntegrity() {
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
        Assert.assertNotNull(selected, "AV-016: No uniquely identifiable selectable Boston-to-London flight");

        PurchasePage purchase = results.chooseFlightByNumber(selected.flightNumber().strip());
        Assert.assertTrue(purchase.isPurchaseFormDisplayed(), "AV-016 [Preconditions]: Purchase form is not displayed");

        verifyPreconditions(purchase);

        verifyStage(purchase, "Stage 1 - initial", "Visa");

        purchase.selectCardTypeByVisibleText("American Express");
        verifyStage(purchase, "Stage 2 - American Express", "American Express");

        purchase.selectCardTypeByVisibleText("Diner's Club");
        verifyStage(purchase, "Stage 3 - Diner's Club", "Diner's Club");

        purchase.selectCardTypeByVisibleText("Visa");
        verifyStage(purchase, "Stage 4 - Visa again", "Visa");

        Assert.assertTrue(purchase.isPurchaseFormDisplayed(),
                "AV-016 [Final]: Purchase form is no longer displayed after card type selection");
    }

    private void verifyPreconditions(PurchasePage purchase) {
        String context = "AV-016 [Preconditions]: Card Type ";
        Assert.assertTrue(purchase.isCardTypeVisible(), context + "dropdown is not visible");
        Assert.assertTrue(purchase.isCardTypeEnabled(), context + "dropdown is not enabled");
        Assert.assertFalse(purchase.isCardTypeMultiple(), context + "dropdown allows multiple selection");

        List<CardTypeOption> options = purchase.getCardTypeOptions();
        Assert.assertEquals(options.size(), EXPECTED_CARD_TYPES.size(),
                context + "option count expected " + EXPECTED_CARD_TYPES.size() + " but found " + options.size()
                        + ": " + options);

        long distinctLabels = options.stream().map(CardTypeOption::label).distinct().count();
        long distinctValues = options.stream().map(CardTypeOption::value).distinct().count();
        Assert.assertEquals(distinctLabels, options.size(), context + "options contain duplicate labels: " + options);
        Assert.assertEquals(distinctValues, options.size(), context + "options contain duplicate values: " + options);

        for (Map.Entry<String, String> expected : EXPECTED_CARD_TYPES.entrySet()) {
            List<CardTypeOption> matches = options.stream()
                    .filter(option -> expected.getKey().equals(option.label()))
                    .toList();
            Assert.assertEquals(matches.size(), 1, context + "option label '" + expected.getKey()
                    + "' expected exactly once but found " + matches.size() + " times: " + options);
            CardTypeOption option = matches.getFirst();
            Assert.assertEquals(option.value(), expected.getValue(), context + "option '" + expected.getKey()
                    + "' value expected '" + expected.getValue() + "' but found '" + option.value() + "'");
            Assert.assertTrue(option.enabled(), context + "option '" + expected.getKey() + "' is not enabled");
        }
    }

    private void verifyStage(PurchasePage purchase, String stage, String expectedLabel) {
        String expectedValue = EXPECTED_CARD_TYPES.get(expectedLabel);
        String context = "AV-016 [" + stage + "]: Card Type ";

        List<CardTypeOption> selectedOptions = purchase.getCardTypeOptions().stream()
                .filter(CardTypeOption::selected)
                .toList();
        Assert.assertEquals(selectedOptions.size(), 1, context + "selected option count expected 1 but found "
                + selectedOptions.size() + ": " + selectedOptions);

        String actualLabel = selectedOptions.getFirst().label();
        Assert.assertEquals(actualLabel, expectedLabel, context + "selected label expected '" + expectedLabel
                + "' but found '" + actualLabel + "'");

        String actualValue = purchase.getCardTypeValue();
        Assert.assertEquals(actualValue, expectedValue, context + "DOM value expected '" + expectedValue
                + "' but found '" + actualValue + "' (selected label '" + actualLabel + "')");
    }
}
