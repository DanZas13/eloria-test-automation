package com.eloria.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FlightSearchPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By departure = By.name("fromPort");
    private final By destination = By.name("toPort");
    private final By submitButton = By.cssSelector("form[action='reserve.php'] input[type='submit']");

    public FlightSearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open() {
        driver.get("https://blazedemo.com/");
    }

    public void selectDeparture(String city) {
        new Select(wait.until(ExpectedConditions.elementToBeClickable(departure)))
                .selectByVisibleText(city);
    }

    public void selectDestination(String city) {
        new Select(wait.until(ExpectedConditions.elementToBeClickable(destination)))
                .selectByVisibleText(city);
    }

    public FlightResultsPage findFlights() {
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
        return new FlightResultsPage(driver);
    }
}
