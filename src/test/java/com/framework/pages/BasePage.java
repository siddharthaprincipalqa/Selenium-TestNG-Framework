package com.framework.pages;

import com.framework.base.BaseTest;
import com.framework.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Objects;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private static final Logger LOG = LoggerFactory.getLogger(BasePage.class);
    protected BasePage(WebDriver driver){
        this.driver = Objects.requireNonNull(driver, "Driver must not be null");
        long timeout = Long.parseLong(ConfigReader.get("timeout.seconds"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }
    protected void click(By locator){
        LOG.debug("Clicking element: {}", locator);
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }
    protected void type(By locator, String text){
        LOG.debug("typing text in element: {}", locator);
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }
    protected String getText(By locator){
        LOG.debug("get the text of element: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }
}
