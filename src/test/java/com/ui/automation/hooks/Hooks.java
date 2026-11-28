package com.ui.automation.hooks;

import com.ui.automation.drivermanager.AppiumDriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Hooks {

    private static final Logger LOGGER = LogManager.getLogger(Hooks.class);

    @Before
    public void setUp(Scenario scenario) {

        LOGGER.info("========================================");
        LOGGER.info("Starting scenario: {}", scenario.getName());
        LOGGER.info("========================================");

        AppiumDriverManager.initializeDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                LOGGER.error("Scenario failed: {}", scenario.getName());
                if(AppiumDriverManager.getDriver() != null) {
                    try {
                        LOGGER.info("Capturing failure screenshot");
                        byte[] screenshot = ((TakesScreenshot) AppiumDriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
                        scenario.attach(screenshot, "image/png", "Failure screenshot");
                        LOGGER.info("Failure screenshot attached successfully");
                    } catch (Exception e) {
                        LOGGER.error("Failed to capture or attach screenshot", e);
                    }
                } else {
                    LOGGER.warn("Cannot capture screenshot: No active driver");
                }
            }
        } finally {
            try {
                AppiumDriverManager.quitDriver();
            } finally {
                LOGGER.info("Scenario: {}", scenario.getName());
                LOGGER.info("Scenario status: {}", scenario.getStatus());
                LOGGER.info("========================================");
            }
        }
    }
}
