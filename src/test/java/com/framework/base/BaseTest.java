package com.framework.base;

import com.framework.driver.DriverFactory;
import com.framework.driver.DriverManager;
import com.framework.listeners.TestListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

@Listeners(TestListener.class)
public abstract class BaseTest {
    private static final Logger LOG = LoggerFactory.getLogger(BaseTest.class);
    @BeforeMethod(alwaysRun = true)
    public void setup(){
        LOG.info("Starting browser");
        DriverManager.setDriver(DriverFactory.createDriver());
        LOG.info("Browser started");
    }
    @AfterMethod(alwaysRun = true)
    public void tearDown(){
        LOG.info("Closing browser");
        DriverManager.quitDriver();
        LOG.info("Browser closed");
    }
}
