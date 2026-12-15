package com.eloria.tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BrowserSmokeTest {
    @Test
    public void verifyPageTitle() {
        WebDriver driver = new ChromeDriver();

        try {
            driver.get("https://www.selenium.dev/selenium/web/web-form.html");
            Assert.assertEquals(driver.getTitle(), "Web form");
            } finally {
            driver.quit();
        }
    }
}
