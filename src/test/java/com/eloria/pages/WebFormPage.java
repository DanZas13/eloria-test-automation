package com.eloria.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class WebFormPage {
    private final WebDriver driver;

    private final By textInput = By.id("my-text-id");
    private final By submitButton = By.cssSelector("button[type='submit']");
    private final By firstRadio = By.id("my-radio-1");
    private final By secondRadio = By.id("my-radio-2");

    public WebFormPage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get("https://www.selenium.dev/selenium/web/web-form.html");
    }

    public void enterText(String text) {
        driver.findElement(textInput).sendKeys(text);
    }

    public ConfirmationPage submit() {
        driver.findElement(submitButton).click();
        return new ConfirmationPage(driver);
    }

    public boolean isFirstRadioSelected() {
        return driver.findElement(firstRadio).isSelected();
    }

    public boolean isSecondRadioSelected() {
        return driver.findElement(secondRadio).isSelected();
    }

    public void selectSecondRadio() {
        driver.findElement(secondRadio).click();
    }
}
