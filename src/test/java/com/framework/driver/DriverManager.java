package com.framework.driver;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DriverManager {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private DriverManager(){}
    public static void setDriver(WebDriver driver){
        if(driver == null){
            throw new IllegalArgumentException("Driver must not be null");
        }
        if(DRIVER.get() != null){
            throw new IllegalStateException("A driver already exist");
        }
        LOG.info("driver is set");
        DRIVER.set(driver);
    }
    public static WebDriver getDriver(){
        WebDriver driver = DRIVER.get();
        if(driver == null){
            throw new IllegalStateException("No driver exist for this thread");
        }
        LOG.info("driver is {}",driver);
        return driver;
    }
    public static void quitDriver(){
        WebDriver driver = DRIVER.get();
        try{
            if(driver != null){
                driver.quit();
            }
        }finally {
            DRIVER.remove();
        }
    }
}
