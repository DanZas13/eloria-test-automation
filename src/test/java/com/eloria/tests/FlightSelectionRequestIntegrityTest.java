package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.FlightResultsPage;
import com.eloria.pages.FlightResultsPage.Flight;
import com.eloria.pages.FlightSearchPage;
import com.eloria.pages.PurchasePage;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.HasDevTools;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FlightSelectionRequestIntegrityTest extends BaseTest {
    private static final Pattern RESULTS_PRICE = Pattern.compile("\\$([0-9]+(?:\\.[0-9]{1,2})?)");
    private static final Pattern PAYLOAD_PRICE = Pattern.compile("[0-9]+(?:\\.[0-9]{1,2})?");
    private static final Duration OBSERVATION_TIMEOUT = Duration.ofSeconds(10);

    @DataProvider(name = "flights", parallel = false)
    public Object[][] flights() {
        return new Object[][] {{"43"}, {"9696"}};
    }

    @Test(dataProvider = "flights",
            description = "AV-011 - Verify the purchase POST request matches the selected flight")
    public void verifyFlightSelectionRequestIntegrity(String flightNumber) {
        String departure = "Boston";
        String destination = "London";
        String context = "AV-011 [flight " + flightNumber + ", " + departure + " to " + destination + "]: ";

        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture(departure);
        search.selectDestination(destination);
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
        Matcher rowPrice = RESULTS_PRICE.matcher(selected.priceText().strip());
        Assert.assertTrue(rowPrice.matches(),
                context + "selected row has a malformed price '" + selected.priceText() + "'");
        BigDecimal expectedPrice = new BigDecimal(rowPrice.group(1));

        String body;
        DevTools devTools = ((HasDevTools) driver).getDevTools();
        try (PurchaseRequestCapture capture = PurchaseRequestCapture.start(devTools)) {
            PurchasePage purchase = results.chooseFlightByNumber(flightNumber);
            Assert.assertTrue(purchase.isPurchaseFormDisplayed(), context + "purchase page is not ready");
            body = capture.awaitSingleRequestBody(new WebDriverWait(driver, OBSERVATION_TIMEOUT), context);
        }

        Map<String, List<String>> form = PurchaseRequestCapture.decodeForm(body, context);

        SoftAssert softly = new SoftAssert();
        verifyTextField(softly, context, form, "fromPort", departure);
        verifyTextField(softly, context, form, "toPort", destination);
        verifyTextField(softly, context, form, "airline", expectedAirline);
        verifyTextField(softly, context, form, "flight", flightNumber);
        String actualPrice = singleValue(softly, context, form, "price", expectedPrice.toPlainString());
        if (actualPrice != null) {
            if (PAYLOAD_PRICE.matcher(actualPrice).matches()) {
                softly.assertTrue(new BigDecimal(actualPrice).compareTo(expectedPrice) == 0, context
                        + "data mismatch - price expected '" + expectedPrice + "' but found '" + actualPrice + "'");
            } else {
                softly.fail(context + "data mismatch - price expected '" + expectedPrice
                        + "' but found malformed value '" + actualPrice + "'");
            }
        }
        softly.assertAll();
    }

    private void verifyTextField(SoftAssert softly, String context, Map<String, List<String>> form,
                                 String field, String expected) {
        String actual = singleValue(softly, context, form, field, expected);
        if (actual != null) {
            softly.assertEquals(actual, expected, context + "data mismatch - " + field
                    + " expected '" + expected + "' but found '" + actual + "'");
        }
    }

    private String singleValue(SoftAssert softly, String context, Map<String, List<String>> form,
                               String field, String expected) {
        List<String> values = form.get(field);
        if (values == null) {
            softly.fail(context + "data mismatch - " + field + " expected '" + expected
                    + "' but the field is missing from the request");
            return null;
        }
        if (values.size() != 1) {
            softly.fail(context + "data mismatch - " + field + " expected '" + expected
                    + "' once but found duplicate values " + values);
            return null;
        }
        return values.getFirst();
    }
}
