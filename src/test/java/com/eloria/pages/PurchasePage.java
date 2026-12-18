package com.eloria.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class PurchasePage {
    private final WebDriver driver;
    private final WebElement form;

    private final By purchaseForm = By.cssSelector("form[action$='/confirmation.php']");
    private final By passengerName = By.id("inputName");
    private final By purchaseButton = By.cssSelector("input[type='submit'][value='Purchase Flight']");

    public PurchasePage(WebDriver driver) {
        this.driver = driver;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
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
}
