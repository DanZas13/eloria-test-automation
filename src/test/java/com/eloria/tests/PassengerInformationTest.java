package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import com.eloria.pages.PurchasePage.PassengerDetails;
import com.eloria.pages.PurchasePage.PassengerField;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

public class PassengerInformationTest extends BaseTest {
    private static final Map<PassengerField, String> EXPECTED_LABELS = Map.of(
            PassengerField.NAME, "Name",
            PassengerField.ADDRESS, "Address",
            PassengerField.CITY, "City",
            PassengerField.STATE, "State",
            PassengerField.ZIP_CODE, "Zip Code");

    @Test(description = "AV-004 - Verify passenger information form entry")
    public void verifyPassengerInformationEntry() {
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
        Assert.assertFalse(selectable.isEmpty(), "AV-004: No selectable Boston-to-London flight");

        String flightNumber = selectable.getFirst().flightNumber().strip();
        PurchasePage purchase = results.chooseFlightByNumber(flightNumber);

        for (PassengerField field : PassengerField.values()) {
            String context = "AV-004: Flight " + flightNumber + " - " + field + " field ";
            Assert.assertTrue(purchase.isFieldVisible(field), context + "is hidden");
            Assert.assertTrue(purchase.isFieldEnabled(field), context + "is disabled");
            Assert.assertTrue(purchase.isFieldEditable(field), context + "is read-only");
            Assert.assertEquals(purchase.getFieldValue(field), "", context + "is not initially empty");
            Assert.assertEquals(purchase.getFieldAccessibleName(field).strip(), EXPECTED_LABELS.get(field),
                    context + "accessible name does not match its visible label");
        }

        PassengerDetails expected = new PassengerDetails(
                "Test Passenger", "100 Example Street", "Boston", "MA", "02108");
        purchase.enterPassengerDetails(expected);

        PassengerDetails actual = purchase.getPassengerDetails();
        assertField("Name", expected.name(), actual.name());
        assertField("Address", expected.address(), actual.address());
        assertField("City", expected.city(), actual.city());
        assertField("State", expected.state(), actual.state());
        assertField("Zip Code", expected.zipCode(), actual.zipCode());

        Assert.assertTrue(purchase.isPurchaseFormDisplayed(),
                "AV-004: Purchase form is no longer displayed after passenger entry");
    }

    private void assertField(String label, String expected, String actual) {
        Assert.assertEquals(actual, expected,
                "AV-004: " + label + " field expected '" + expected + "' but found '" + actual + "'");
    }
}
