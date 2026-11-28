package com.framework.driver;

import com.framework.base.BaseTest;
import com.framework.config.ConfigReader;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Locale;

public final class DriverFactory {
    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);
    private DriverFactory(){}
    public static WebDriver createDriver(){
        String browser = ConfigReader.get("browser").toLowerCase(Locale.ROOT);
        boolean headless = Boolean.parseBoolean(ConfigReader.get("headless"));
        String mode = ConfigReader.get("execution.mode").toLowerCase(Locale.ROOT);
        if (!mode.equals("local") && !mode.equals("grid")) {
            throw new IllegalArgumentException(
                    "Unsupported execution mode: " + mode
            );
        }
        LOG.info("going to open the browser {}", browser);
        return switch (browser){
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if(headless){
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }
                yield mode.equals("grid")
                        ? createRemoteDriver(options)
                        : new ChromeDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if(headless){
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }
                yield mode.equals("grid")
                        ? createRemoteDriver(options)
                        : new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: "+ browser);
        };
    }
    private static WebDriver createRemoteDriver(Capabilities options){
        String gridURL = ConfigReader.get("grid.url");
        try{
            return new RemoteWebDriver(URI.create(gridURL).toURL(), options);
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid Grid URL: " + gridURL, e
            );
        }
    }
}
