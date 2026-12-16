package com.eloria.tests;

import com.eloria.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class WebFormTest extends BaseTest {
    @Test
    public void verifySuccessfulFormSubmission() {
        driver.get("https://www.selenium.dev/selenium/web/web-form.html");

        WebElement textInput = driver.findElement(By.id("my-text-id"));
        textInput.sendKeys("Eloria Airlines");

        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement confirmationMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("message")));
        String actualMessage = confirmationMessage.getText();

        Assert.assertEquals(actualMessage, "Received!");
    }
}
