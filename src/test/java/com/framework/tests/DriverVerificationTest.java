package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.config.ConfigReader;
import com.framework.driver.DriverManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DriverVerificationTest extends BaseTest {
    private static final Logger LOG = LoggerFactory.getLogger(DriverVerificationTest.class);
    @Test(groups = {"smoke"})
    public void browserSessionShouldStart(){
        LOG.info("test is going to start");
        String windowHandle = DriverManager.getDriver().getWindowHandle();
        Assert.assertFalse(windowHandle.isBlank(), "browser should have a valid window handle.");
        DriverManager.getDriver().get(ConfigReader.get("base.url"));
        LOG.info("test is going to end");
    }

    @Test(groups = "smoke")
    public void browserShouldNavigate() {
        DriverManager.getDriver().get(ConfigReader.get("base.url"));

        Assert.assertEquals(
                DriverManager.getDriver().getCurrentUrl(),
                ConfigReader.get("base.url")
        );
    }
}
