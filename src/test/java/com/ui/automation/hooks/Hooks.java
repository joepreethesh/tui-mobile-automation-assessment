package com.ui.automation.hooks;

import com.ui.automation.drivermanager.AppiumDriverManager;
import io.appium.java_client.AppiumDriver;
import com.ui.automation.utils.ConfigReader;
import io.cucumber.java.Status;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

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
        AppiumDriver driver = AppiumDriverManager.getDriver();
        scenario.log("Platform: " + driver.getCapabilities().getPlatformName());
        scenario.log("Device UDID: " + driver.getCapabilities().getCapability("appium:udid"));
        scenario.log("Device Name: " + driver.getCapabilities().getCapability("appium:deviceName"));
        scenario.log("Platform Version: " + driver.getCapabilities().getCapability("appium:platformVersion"));
        scenario.log("System Port: " + driver.getCapabilities().getCapability("appium:systemPort"));
        scenario.log("Session ID: " + driver.getSessionId());
        scenario.log("Execution Thread: " + Thread.currentThread().getName());
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                LOGGER.error("Scenario failed: {}", scenario.getName());
                if (ConfigReader.getBoolean("screenshot.on.failure")) {
                    captureScreenshot(scenario, "Failure");
                }
            } else if (scenario.getStatus() == Status.PASSED) {
                if (ConfigReader.getBoolean("screenshot.on.success")) {
                    captureScreenshot(scenario, "Success");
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

    private void captureScreenshot(Scenario scenario, String status) {
        AppiumDriver driver = AppiumDriverManager.getDriver();
        if (driver == null) {
            LOGGER.warn("Cannot capture screenshot: No active driver");
            return;
        }
        try {
            LOGGER.info("Capturing {} screenshot", status);
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", status + " screenshot");
            LOGGER.info("{} screenshot attached successfully", status);
            Path screenshotDirectory = Path.of("target", "screenshots", status.toLowerCase());
            Files.createDirectories(screenshotDirectory);
            String scenarioName = scenario.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = scenarioName + "_" + UUID.randomUUID() + ".png";
            Path screenshotPath = screenshotDirectory.resolve(fileName);
            Files.write(screenshotPath, screenshot);
            LOGGER.info("Screenshot saved: {}", screenshotPath);
        } catch (Exception e) {
            LOGGER.error("Failed to capture or save screenshot", e);
        }
    }
}
