package com.eloria.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class FlightResultsPage {
    private final WebDriverWait wait;

    private final By routeHeading = By.tagName("h3");
    private final By resultsTable = By.cssSelector("table.table");
    private final By departureHeader = By.cssSelector("table.table th:nth-of-type(4)");
    private final By arrivalHeader = By.cssSelector("table.table th:nth-of-type(5)");
    private final By flightRows = By.cssSelector("tbody tr");
    private final By rowCells = By.xpath("./td");
    private final By selectionButton = By.cssSelector("input[type='submit'][value='Choose This Flight']");

    public record Flight(int cellCount, String flightNumber, String airline, String priceText,
                         boolean selectionButtonVisible, boolean selectionButtonEnabled) {}

    public FlightResultsPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getRouteHeading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(routeHeading)).getText();
    }

    public String getDepartureHeader() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(departureHeader)).getText();
    }

    public String getArrivalHeader() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(arrivalHeader)).getText();
    }

    public List<Flight> getDisplayedFlights() {
        WebElement table = wait.until(ExpectedConditions.visibilityOfElementLocated(resultsTable));
        List<Flight> flights = new ArrayList<>();

        for (WebElement row : table.findElements(flightRows)) {
            if (row.isDisplayed()) {
                flights.add(readFlight(row));
            }
        }
        return List.copyOf(flights);
    }

    private Flight readFlight(WebElement row) {
        List<WebElement> cells = row.findElements(rowCells);
        List<WebElement> buttons = row.findElements(selectionButton);
        WebElement button = buttons.isEmpty() ? null : buttons.getFirst();

        return new Flight(cells.size(), cellText(cells, 1), cellText(cells, 2), cellText(cells, 5),
                button != null && button.isDisplayed(), button != null && button.isEnabled());
    }

    private String cellText(List<WebElement> cells, int index) {
        return index < cells.size() ? cells.get(index).getText() : "";
    }
}
