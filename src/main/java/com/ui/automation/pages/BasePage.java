package com.ui.automation.pages;

import com.ui.automation.drivermanager.AppiumDriverManager;
import com.ui.automation.utils.ConfigReader;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BasePage {

    private static final Logger LOGGER = LogManager.getLogger(BasePage.class);
    protected final WebDriverWait wait;

    protected BasePage(AppiumDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
    }

    protected void type(WebElement element, String value) {
        LOGGER.debug("Entering text into element");
        String platform = ConfigReader.get("platform.name");
        click(element);
        if ("Android".equalsIgnoreCase(platform)) {
            LOGGER.debug("Waiting for Android element to receive focus");
            wait.until(ExpectedConditions.attributeToBe(element, "focused", "true"));
            ((JavascriptExecutor) AppiumDriverManager.getDriver()).executeScript("mobile: type", Map.of("text", value));
        } else if ("iOS".equalsIgnoreCase(platform)) {
            LOGGER.debug("Entering text using iOS sendKeys");
            element.sendKeys(value);
        } else {
            throw new UnsupportedOperationException("Text entry is not supported for platform: " + platform);
        }
        LOGGER.debug("Text entered successfully");
    }

    protected void click(WebElement element) {
        LOGGER.debug("Waiting for element to be clickable");
        WebElement clickableElement = wait.until(ExpectedConditions.elementToBeClickable(element));
        clickableElement.click();
        LOGGER.debug("Element clicked successfully");
    }

    protected boolean visible(WebElement element) {
        LOGGER.debug("Checking element visibility");
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
            LOGGER.debug("Element is visible");
            return true;
        } catch (TimeoutException e) {
            LOGGER.debug("Element is not visible within the configured timeout");
            return false;
        }
    }

    protected void backgroundApp(int seconds) {
        LOGGER.info("Sending application to background for {} seconds", seconds);

        AppiumDriver driver = AppiumDriverManager.getDriver();

        if (!(driver instanceof InteractsWithApps)) {
            throw new UnsupportedOperationException(
                    "Current driver does not support background application operations");
        }

        InteractsWithApps appDriver = (InteractsWithApps) driver;
        appDriver.runAppInBackground(Duration.ofSeconds(seconds));

        LOGGER.info("Application resumed from background");
    }

    protected String getText(WebElement element) {
        LOGGER.debug("Retrieving text from element");
        String text =  wait.until(ExpectedConditions.visibilityOf(element)).getText();
        LOGGER.debug("Element text retrieved successfully");
        return text;
    }
}

