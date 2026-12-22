package com.eloria.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;

public class PurchasePage {
    public enum PassengerField { NAME, ADDRESS, CITY, STATE, ZIP_CODE }

    public record PassengerDetails(String name, String address, String city, String state, String zipCode) {}

    private final WebDriver driver;
    private final WebElement form;
    private final WebDriverWait wait;

    private final By purchaseForm = By.cssSelector("form[action$='/confirmation.php']");
    private final By passengerName = By.id("inputName");
    private final By purchaseButton = By.cssSelector("input[type='submit'][value='Purchase Flight']");
    private final By summaryRoute = By.xpath("//h2[starts-with(normalize-space(.), 'Your flight from ')]");
    private final Map<PassengerField, By> passengerFields = Map.of(
            PassengerField.NAME, passengerName,
            PassengerField.ADDRESS, By.id("address"),
            PassengerField.CITY, By.id("city"),
            PassengerField.STATE, By.id("state"),
            PassengerField.ZIP_CODE, By.id("zipCode"));

    public PurchasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.form = wait.until(ExpectedConditions.visibilityOfElementLocated(purchaseForm));
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public boolean isPassengerNameVisible() {
        return form.findElement(passengerName).isDisplayed();
    }

    public boolean isPassengerNameEnabled() {
        return form.findElement(passengerName).isEnabled();
    }

    public boolean isPurchaseButtonVisible() {
        return form.findElement(purchaseButton).isDisplayed();
    }

    public boolean isPurchaseButtonEnabled() {
        return form.findElement(purchaseButton).isEnabled();
    }

    public boolean isPurchaseFormDisplayed() {
        return driver.findElements(purchaseForm).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean isFieldVisible(PassengerField field) {
        return passengerInput(field).isDisplayed();
    }

    public boolean isFieldEnabled(PassengerField field) {
        return passengerInput(field).isEnabled();
    }

    public boolean isFieldEditable(PassengerField field) {
        WebElement input = passengerInput(field);
        return input.isEnabled() && !"true".equals(input.getDomProperty("readOnly"));
    }

    public String getFieldAccessibleName(PassengerField field) {
        return passengerInput(field).getAccessibleName();
    }

    public boolean isFieldFocused(PassengerField field) {
        return passengerInput(field).equals(driver.switchTo().activeElement());
    }

    public String getFieldValue(PassengerField field) {
        return passengerInput(field).getDomProperty("value");
    }

    public void enterPassengerDetails(PassengerDetails details) {
        passengerInput(PassengerField.NAME).sendKeys(details.name());
        passengerInput(PassengerField.ADDRESS).sendKeys(details.address());
        passengerInput(PassengerField.CITY).sendKeys(details.city());
        passengerInput(PassengerField.STATE).sendKeys(details.state());
        passengerInput(PassengerField.ZIP_CODE).sendKeys(details.zipCode(), Keys.TAB);
    }

    public void replacePassengerField(PassengerField field, String value) {
        WebElement input = passengerInput(field);
        input.clear();
        input.sendKeys(value, Keys.TAB);
    }

    public PassengerDetails getPassengerDetails() {
        return new PassengerDetails(
                getFieldValue(PassengerField.NAME),
                getFieldValue(PassengerField.ADDRESS),
                getFieldValue(PassengerField.CITY),
                getFieldValue(PassengerField.STATE),
                getFieldValue(PassengerField.ZIP_CODE));
    }

    private WebElement passengerInput(PassengerField field) {
        return form.findElement(passengerFields.get(field));
    }

    public String getPriceText() {
        return displayedAmount("Price:");
    }

    public String getFeesAndTaxesText() {
        return displayedAmount("Arbitrary Fees and Taxes:");
    }

    public String getTotalCostText() {
        return displayedAmount("Total Cost:");
    }

    public String getSummaryRouteText() {
        return driver.findElements(summaryRoute).stream()
                .filter(WebElement::isDisplayed)
                .map(heading -> heading.getText().strip())
                .filter(text -> !text.isEmpty())
                .findFirst()
                .orElse("<route unavailable>");
    }

    public String getSummaryAirlineText() {
        return displayedAmount("Airline:");
    }

    public String getSummaryFlightNumberText() {
        return displayedAmount("Flight Number:");
    }

    private String displayedAmount(String label) {
        By paragraph = By.xpath("//p[starts-with(normalize-space(.), '" + label + "')]");
        String text = wait.until(ExpectedConditions.visibilityOfElementLocated(paragraph)).getText().strip();
        if (!text.startsWith(label)) {
            throw new IllegalStateException("Expected label '" + label + "' in displayed text '" + text + "'");
        }
        return text.substring(label.length()).strip();
    }
}
