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

public class PassengerDataModificationTest extends BaseTest {
    @Test(description = "AV-008 - Verify modification of individual passenger fields")
    public void verifyPassengerDataModification() {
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
        Assert.assertFalse(selectable.isEmpty(), "AV-008: No selectable Boston-to-London flight");

        String flightNumber = selectable.getFirst().flightNumber().strip();
        PurchasePage purchase = results.chooseFlightByNumber(flightNumber);

        PassengerDetails initial = new PassengerDetails(
                "Test Passenger", "100 Example Street", "Cambridge", "MA", "02139");
        purchase.enterPassengerDetails(initial);
        verifyDetails("Initial entry", initial, purchase.getPassengerDetails());

        purchase.replacePassengerField(PassengerField.CITY, "Boston");
        PassengerDetails afterCityChange = new PassengerDetails(
                "Test Passenger", "100 Example Street", "Boston", "MA", "02139");
        verifyDetails("After City change", afterCityChange, purchase.getPassengerDetails());

        purchase.replacePassengerField(PassengerField.ZIP_CODE, "02108");
        PassengerDetails afterZipChange = new PassengerDetails(
                "Test Passenger", "100 Example Street", "Boston", "MA", "02108");
        verifyDetails("After Zip Code change", afterZipChange, purchase.getPassengerDetails());

        Assert.assertTrue(purchase.isPurchaseFormDisplayed(),
                "AV-008: Purchase form is no longer displayed after passenger data modification");
    }

    private void verifyDetails(String stage, PassengerDetails expected, PassengerDetails actual) {
        assertField(stage, "Name", expected.name(), actual.name());
        assertField(stage, "Address", expected.address(), actual.address());
        assertField(stage, "City", expected.city(), actual.city());
        assertField(stage, "State", expected.state(), actual.state());
        assertField(stage, "Zip Code", expected.zipCode(), actual.zipCode());
    }

    private void assertField(String stage, String field, String expected, String actual) {
        Assert.assertEquals(actual, expected,
                "AV-008 [" + stage + "]: " + field + " field expected '" + expected + "' but found '" + actual + "'");
    }
}
