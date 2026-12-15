package com.eloria.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

public class EnvironmentSmokeTest {
    @Test
    public void verifyBasicCalculation() {
        Assert.assertEquals(2 + 2, 4);
    }
}
