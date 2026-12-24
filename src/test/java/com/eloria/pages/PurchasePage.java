package com.eloria.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public class PurchasePage {
    public enum PassengerField { NAME, ADDRESS, CITY, STATE, ZIP_CODE }

    public record PassengerDetails(String name, String address, String city, String state, String zipCode) {}

    public record CardTypeOption(String label, String value, boolean enabled, boolean selected) {}

    public record CardTypeLabelDiagnostics(int dropdownCount, boolean dropdownInForm, String dropdownTagName,
                                           boolean dropdownVisible, int labelCount, String labelText,
                                           String labelFor, String dropdownId, String accessibleName,
                                           boolean labelControlsDropdown) {}

    private final WebDriver driver;
    private final WebElement form;
    private final WebDriverWait wait;

    private final By purchaseForm = By.cssSelector("form[action$='/confirmation.php']");
    private final By passengerName = By.id("inputName");
    private final By purchaseButton = By.cssSelector("input[type='submit'][value='Purchase Flight']");
    private final By summaryRoute = By.xpath("//h2[starts-with(normalize-space(.), 'Your flight from ')]");
    private final By cardType = By.id("cardType");
    private final By formLabels = By.tagName("label");
    private final String cardTypeCaption = "Card Type";
    private static final String LABEL_CAPTION_SCRIPT = """
            const excluded = ['SELECT', 'OPTION', 'OPTGROUP', 'DATALIST', 'TEXTAREA', 'BUTTON', 'SCRIPT', 'STYLE'];
            const caption = node => Array.from(node.childNodes).map(child => {
                if (child.nodeType === Node.TEXT_NODE) return child.nodeValue;
                if (child.nodeType === Node.ELEMENT_NODE && !excluded.includes(child.tagName)) return caption(child);
                return '';
            }).join('');
            return caption(arguments[0]).replace(/\\s+/g, ' ').trim();
            """;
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

    public boolean isCardTypeVisible() {
        return form.findElement(cardType).isDisplayed();
    }

    public boolean isCardTypeEnabled() {
        return form.findElement(cardType).isEnabled();
    }

    public boolean isCardTypeMultiple() {
        return cardTypeSelect().isMultiple();
    }

    public List<CardTypeOption> getCardTypeOptions() {
        return cardTypeSelect().getOptions().stream()
                .map(option -> new CardTypeOption(
                        option.getText(),
                        option.getDomProperty("value"),
                        option.isEnabled(),
                        option.isSelected()))
                .toList();
    }

    public void selectCardTypeByVisibleText(String label) {
        cardTypeSelect().selectByVisibleText(label);
    }

    public String getCardTypeValue() {
        return form.findElement(cardType).getDomProperty("value");
    }

    private Select cardTypeSelect() {
        return new Select(form.findElement(cardType));
    }

    public CardTypeLabelDiagnostics getCardTypeLabelDiagnostics() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        List<WebElement> dropdowns = driver.findElements(cardType);
        List<WebElement> labels = form.findElements(formLabels).stream()
                .filter(WebElement::isDisplayed)
                .filter(label -> cardTypeCaption.equals(js.executeScript(LABEL_CAPTION_SCRIPT, label)))
                .toList();

        if (dropdowns.size() != 1) {
            return new CardTypeLabelDiagnostics(dropdowns.size(), false, null, false, labels.size(),
                    null, null, null, null, false);
        }
        WebElement dropdown = dropdowns.getFirst();
        List<WebElement> formDropdowns = form.findElements(cardType);
        boolean inForm = formDropdowns.size() == 1 && formDropdowns.getFirst().equals(dropdown);
        String tagName = dropdown.getTagName().toLowerCase();
        boolean visible = dropdown.isDisplayed();

        if (labels.size() != 1) {
            return new CardTypeLabelDiagnostics(1, inForm, tagName, visible, labels.size(),
                    null, null, dropdown.getDomAttribute("id"), null, false);
        }
        WebElement label = labels.getFirst();
        Object controlsDropdown = js.executeScript("return arguments[0].control === arguments[1];", label, dropdown);
        return new CardTypeLabelDiagnostics(
                1,
                inForm,
                tagName,
                visible,
                1,
                (String) js.executeScript(LABEL_CAPTION_SCRIPT, label),
                label.getDomAttribute("for"),
                dropdown.getDomAttribute("id"),
                dropdown.getAccessibleName(),
                Boolean.TRUE.equals(controlsDropdown));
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
