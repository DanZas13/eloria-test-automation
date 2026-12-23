package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import com.eloria.pages.PurchasePage.PassengerField;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class InternationalPassengerNameTest extends BaseTest {

    @DataProvider(name = "internationalNames", parallel = false)
    public Object[][] internationalNames() {
        Object[][] cases = {
                {"INT-01", "Jos\u00E9 Garc\u00EDa"},
                {"INT-02", "Jose\u0301 Garc\u00EDa"},
                {"INT-03", "Sean O'Connor"},
                {"INT-04", "Sean O\u2019Connor"},
                {"INT-05", "\u041E\u043B\u0435\u043A\u0441\u0430\u043D\u0434\u0440 "
                        + "\u041A\u043E\u0432\u0430\u043B\u044C\u0447\u0443\u043A"},
                {"INT-06", "\u674E \u660E"},
        };
        long uniqueIds = Arrays.stream(cases).map(entry -> entry[0]).distinct().count();
        long uniqueNames = Arrays.stream(cases).map(entry -> entry[1]).distinct().count();
        if (cases.length != 6 || uniqueIds != 6 || uniqueNames != 6) {
            throw new IllegalStateException("AV-015: Expected 6 cases with unique IDs and names but found "
                    + cases.length + " cases, " + uniqueIds + " unique IDs, " + uniqueNames + " unique names");
        }
        return cases;
    }

    @Test(dataProvider = "internationalNames", description = "AV-015 - Verify international passenger name integrity")
    public void verifyInternationalPassengerNameIntegrity(String caseId, String expectedName) {
        String context = "AV-015 [" + caseId + "]: ";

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
        Assert.assertNotNull(selected, context + "No uniquely identifiable selectable Boston-to-London flight");

        PurchasePage purchase = results.chooseFlightByNumber(selected.flightNumber().strip());
        Assert.assertTrue(purchase.isPurchaseFormDisplayed(), context + "Purchase form is not displayed");
        Assert.assertTrue(purchase.isFieldVisible(PassengerField.NAME), context + "Name field is not visible");
        Assert.assertTrue(purchase.isFieldEnabled(PassengerField.NAME), context + "Name field is not enabled");
        Assert.assertTrue(purchase.isFieldEditable(PassengerField.NAME), context + "Name field is not editable");

        purchase.replacePassengerField(PassengerField.NAME, expectedName);
        Assert.assertFalse(purchase.isFieldFocused(PassengerField.NAME),
                context + "Name field still has focus after entry");

        String actualName = purchase.getFieldValue(PassengerField.NAME);
        if (!Objects.equals(actualName, expectedName)) {
            Assert.fail(context + "Name mismatch; expected " + describe(expectedName)
                    + "; actual " + describe(actualName)
                    + "; NFC-equivalent (informational): " + nfcEquivalent(expectedName, actualName));
        }
    }

    private String describe(String value) {
        if (value == null) {
            return "<null>";
        }
        String codePoints = value.codePoints()
                .mapToObj(codePoint -> String.format("U+%04X", codePoint))
                .collect(Collectors.joining(" "));
        return "'" + value + "' (UTF-16 length " + value.length() + ", code points "
                + value.codePointCount(0, value.length()) + ": " + codePoints + ")";
    }

    private boolean nfcEquivalent(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return Normalizer.normalize(expected, Normalizer.Form.NFC)
                .equals(Normalizer.normalize(actual, Normalizer.Form.NFC));
    }
}
