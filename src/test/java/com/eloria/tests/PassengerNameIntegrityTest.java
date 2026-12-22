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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PassengerNameIntegrityTest extends BaseTest {
    private static final List<String> FIRST_NAMES = List.of("Anne", "Anne Marie", "Anne-Marie");
    private static final List<String> LAST_NAMES = List.of("Smith", "Smith Jones", "Smith-Jones");

    @DataProvider(name = "passengerNames", parallel = false)
    public Object[][] passengerNames() {
        List<Object[]> cases = new ArrayList<>();
        for (String firstName : FIRST_NAMES) {
            for (String lastName : LAST_NAMES) {
                cases.add(new Object[] {String.format("%02d", cases.size() + 1), firstName + " " + lastName});
            }
        }
        long uniqueNames = cases.stream().map(entry -> entry[1]).collect(Collectors.toCollection(HashSet::new)).size();
        if (cases.size() != 9 || uniqueNames != 9) {
            throw new IllegalStateException("AV-014: Expected 9 unique name combinations but generated "
                    + cases.size() + " with " + uniqueNames + " unique");
        }
        return cases.toArray(new Object[0][]);
    }

    @Test(dataProvider = "passengerNames", description = "AV-014 - Verify passenger name input integrity")
    public void verifyPassengerNameIntegrity(String caseId, String expectedName) {
        String context = "AV-014 [case " + caseId + "]: ";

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
        Assert.assertEquals(actualName, expectedName, context + "Name expected " + describe(expectedName)
                + " but found " + describe(actualName));
    }

    private String describe(String value) {
        return value == null ? "<null>" : "'" + value + "' (length " + value.length() + ")";
    }
}
