package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import com.eloria.pages.PurchasePage.CardTypeLabelDiagnostics;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CardTypeAccessibilityCheck extends BaseTest {
    private static final String EXPECTED_ACCESSIBLE_NAME = "Card Type";

    @Test(description = "AV-017 - Diagnose Card Type accessible name and label association")
    public void verifyCardTypeAccessibility() {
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
        Assert.assertNotNull(selected, "AV-017: No uniquely identifiable selectable Boston-to-London flight");

        PurchasePage purchase = results.chooseFlightByNumber(selected.flightNumber().strip());
        String context = "AV-017 [Preconditions]: ";
        Assert.assertTrue(purchase.isPurchaseFormDisplayed(), context + "Purchase form is not displayed");

        CardTypeLabelDiagnostics diagnostics = purchase.getCardTypeLabelDiagnostics();
        Assert.assertEquals(diagnostics.dropdownCount(), 1,
                context + "cardType element count expected 1 but found " + diagnostics.dropdownCount());
        Assert.assertTrue(diagnostics.dropdownInForm(),
                context + "cardType element expected inside the purchase form but it is not");
        Assert.assertEquals(diagnostics.dropdownTagName(), "select",
                context + "cardType element tag expected 'select' but found " + describe(diagnostics.dropdownTagName()));
        Assert.assertTrue(diagnostics.dropdownVisible(), context + "Card Type dropdown expected visible but it is not");
        Assert.assertEquals(diagnostics.labelCount(), 1,
                context + "visible 'Card Type' label count expected 1 but found " + diagnostics.labelCount());

        String summary = "; diagnostics: label caption " + describe(diagnostics.labelText())
                + ", label for " + describe(diagnostics.labelFor())
                + ", dropdown id " + describe(diagnostics.dropdownId())
                + ", accessible name " + describe(diagnostics.accessibleName())
                + ", label.control is dropdown " + diagnostics.labelControlsDropdown();

        SoftAssert softly = new SoftAssert();
        softly.assertEquals(diagnostics.accessibleName(), EXPECTED_ACCESSIBLE_NAME,
                "AV-017 [Accessible name]: expected " + describe(EXPECTED_ACCESSIBLE_NAME)
                        + " but found " + describe(diagnostics.accessibleName()) + summary);
        softly.assertTrue(diagnostics.labelControlsDropdown(),
                "AV-017 [Label association]: expected the visible 'Card Type' label to be programmatically"
                        + " associated with the dropdown (label.control) but it is not" + summary);
        softly.assertAll();
    }

    private String describe(String value) {
        if (value == null) {
            return "<null>";
        }
        return value.isEmpty() ? "<empty>" : "'" + value + "'";
    }
}
