package com.eloria.tests;

import com.eloria.base.BaseTest;
import com.eloria.pages.ConfirmationPage;
import com.eloria.pages.WebFormPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class WebFormTest extends BaseTest {
    @Test
    public void verifySuccessfulFormSubmission() {
        WebFormPage webFormPage = new WebFormPage(driver);

        webFormPage.open();
        webFormPage.enterText("Eloria Airlines");

        ConfirmationPage confirmationPage = webFormPage.submit();
        String actualMessage = confirmationPage.getConfirmationMessage();

        Assert.assertEquals(actualMessage, "Received!");
    }
}
