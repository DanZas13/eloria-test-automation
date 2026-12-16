package com.eloria.tests;

import com.eloria.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BrowserSmokeTest extends BaseTest {
    @Test
    public void verifyPageTitle() {
        driver.get("https://www.selenium.dev/selenium/web/web-form.html");
        Assert.assertEquals(driver.getTitle(), "Web form");
    }
}
