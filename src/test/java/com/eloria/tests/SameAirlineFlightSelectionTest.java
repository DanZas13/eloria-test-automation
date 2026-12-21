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
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SameAirlineFlightSelectionTest extends BaseTest {
    private static final Pattern RESULTS_PRICE = Pattern.compile("\\$([0-9]+(?:\\.[0-9]{1,2})?)");
    private static final Pattern PAYLOAD_PRICE = Pattern.compile("[0-9]+(?:\\.[0-9]{1,2})?");
    private static final Duration OBSERVATION_TIMEOUT = Duration.ofSeconds(10);

    private record Candidate(int rowNumber, String airline, String flightNumber, BigDecimal price) {}

    @Test(description = "AV-012 - Verify the purchase POST request for a later flight of the same airline")
    public void verifySameAirlineDifferentFlightSelection() {
        String departure = "Boston";
        String destination = "London";
        String route = departure + " to " + destination;

        FlightSearchPage search = new FlightSearchPage(driver);
        search.open();
        search.selectDeparture(departure);
        search.selectDestination(destination);
        FlightResultsPage results = search.findFlights();

        List<Flight> flights = results.getDisplayedFlights();
        Assert.assertFalse(flights.isEmpty(), "AV-012 [" + route + "]: Expected at least one displayed flight");

        Map<String, Integer> numberCounts = new LinkedHashMap<>();
        for (Flight flight : flights) {
            numberCounts.merge(flight.flightNumber().strip(), 1, Integer::sum);
        }

        Map<String, List<Flight>> selectableByAirline = new LinkedHashMap<>();
        for (Flight flight : flights) {
            List<Flight> rows = selectableByAirline.computeIfAbsent(flight.airline().strip(), a -> new ArrayList<>());
            if (flight.selectionButtonVisible() && flight.selectionButtonEnabled()) {
                rows.add(flight);
            }
        }

        Candidate reference = null;
        Candidate target = null;
        Map<String, String> airlineSummary = new LinkedHashMap<>();
        for (Map.Entry<String, List<Flight>> entry : selectableByAirline.entrySet()) {
            String airline = entry.getKey();
            List<Flight> rows = entry.getValue();
            airlineSummary.put(airline.isEmpty() ? "<blank>" : airline, rows.size() + " selectable");
            if (airline.isEmpty() || rows.size() < 2 || target != null) {
                continue;
            }
            Candidate first = toCandidate(rows.getFirst(), flights, numberCounts);
            if (first == null) {
                airlineSummary.put(airline, rows.size() + " selectable, first selectable row (row "
                        + (flights.indexOf(rows.getFirst()) + 1)
                        + ") invalid as reference: blank or duplicate flight number, or invalid price");
                continue;
            }
            for (Flight later : rows.subList(1, rows.size())) {
                Candidate candidate = toCandidate(later, flights, numberCounts);
                if (candidate != null && !candidate.flightNumber().equals(first.flightNumber())
                        && candidate.price().compareTo(first.price()) != 0) {
                    reference = first;
                    target = candidate;
                    break;
                }
            }
            if (target == null) {
                airlineSummary.put(airline, rows.size() + " selectable, no later unique flight with a different fare");
            }
        }

        Assert.assertNotNull(target, "AV-012 [" + route + "]: test data unavailable - no airline has a reference"
                + " flight and a later selectable flight with a unique number and different fare; per-airline: "
                + airlineSummary);

        String context = "AV-012 [" + route + ", airline '" + target.airline() + "', reference flight "
                + reference.flightNumber() + " (row " + reference.rowNumber() + ", " + reference.price()
                + "), selected flight " + target.flightNumber() + " (row " + target.rowNumber() + ")]: ";

        String body;
        DevTools devTools = ((HasDevTools) driver).getDevTools();
        try (PurchaseRequestCapture capture = PurchaseRequestCapture.start(devTools)) {
            PurchasePage purchase = results.chooseFlightByNumber(target.flightNumber());
            Assert.assertTrue(purchase.isPurchaseFormDisplayed(), context + "purchase page is not ready");
            body = capture.awaitSingleRequestBody(new WebDriverWait(driver, OBSERVATION_TIMEOUT), context);
        }

        Map<String, List<String>> form = PurchaseRequestCapture.decodeForm(body, context);

        SoftAssert softly = new SoftAssert();
        verifyTextField(softly, context, form, "fromPort", departure);
        verifyTextField(softly, context, form, "toPort", destination);
        verifyTextField(softly, context, form, "airline", target.airline());

        String actualFlight = singleValue(softly, context, form, "flight", target.flightNumber());
        if (actualFlight != null) {
            softly.assertEquals(actualFlight, target.flightNumber(), context + "data mismatch - flight expected '"
                    + target.flightNumber() + "' but found '" + actualFlight + "'");
            softly.assertNotEquals(actualFlight, reference.flightNumber(), context
                    + "data mismatch - flight '" + actualFlight + "' equals the reference flight");
        }

        String actualPrice = singleValue(softly, context, form, "price", target.price().toPlainString());
        if (actualPrice != null) {
            if (PAYLOAD_PRICE.matcher(actualPrice).matches()) {
                BigDecimal price = new BigDecimal(actualPrice);
                softly.assertTrue(price.compareTo(target.price()) == 0, context
                        + "data mismatch - price expected '" + target.price() + "' but found '" + actualPrice + "'");
                softly.assertTrue(price.compareTo(reference.price()) != 0, context
                        + "data mismatch - price '" + actualPrice + "' equals the reference fare " + reference.price());
            } else {
                softly.fail(context + "data mismatch - price expected '" + target.price()
                        + "' but found malformed value '" + actualPrice + "'");
            }
        }
        softly.assertAll();
    }

    private Candidate toCandidate(Flight flight, List<Flight> flights, Map<String, Integer> numberCounts) {
        String number = flight.flightNumber().strip();
        String airline = flight.airline().strip();
        Matcher price = RESULTS_PRICE.matcher(flight.priceText().strip());
        if (number.isEmpty() || airline.isEmpty() || numberCounts.get(number) != 1 || !price.matches()) {
            return null;
        }
        BigDecimal amount = new BigDecimal(price.group(1));
        if (amount.signum() <= 0) {
            return null;
        }
        return new Candidate(flights.indexOf(flight) + 1, airline, number, amount);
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
