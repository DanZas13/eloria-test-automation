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

    @Test
    public void verifyRadioButtonSelection() {
        WebFormPage webFormPage = new WebFormPage(driver);
        webFormPage.open();

        Assert.assertTrue(webFormPage.isFirstRadioSelected(),
                "First radio button should be selected by default");

        Assert.assertFalse(webFormPage.isSecondRadioSelected(),
                "Second radio button should be unselected by default");

        webFormPage.selectSecondRadio();

        Assert.assertTrue(webFormPage.isSecondRadioSelected(),
                "Second radio button should be selected after clicking it");

        Assert.assertFalse(webFormPage.isFirstRadioSelected(),
                "First radio button should be deselected after selecting the second");
    }
}
