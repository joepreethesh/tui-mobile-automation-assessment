package com.ui.automation.drivermanager;

import com.ui.automation.utils.ConfigReader;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;

public class AppiumCapability {

    private static final Logger LOGGER = LogManager.getLogger(AppiumCapability.class);

    public static UiAutomator2Options getAndroidOptions() {
        LOGGER.debug("Configuring Android capabilities");
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(ConfigReader.get("device.name"))
                .setAutomationName(ConfigReader.get("automation.name"))
                .setNoReset(ConfigReader.getBoolean("app.noReset"))
                .setFullReset(ConfigReader.getBoolean("app.fullReset"))
                .setNewCommandTimeout(Duration.ofSeconds(ConfigReader.getInt("new.command.timeout")));
        String platformVersion = ConfigReader.get("platform.version");

        if (!platformVersion.isBlank()) {
            options.setPlatformVersion(platformVersion);
        }
        return options;
    }

    public static XCUITestOptions getIOSOptions() {
        LOGGER.debug("Configuring iOS capabilities");

        XCUITestOptions options = new XCUITestOptions()
                .setAutomationName(ConfigReader.get("ios.automation.name"))
                .setNoReset(ConfigReader.getBoolean("app.noReset"))
                .setFullReset(ConfigReader.getBoolean("app.fullReset"))
                .setNewCommandTimeout(Duration.ofSeconds(ConfigReader.getInt("new.command.timeout")));
        String deviceName = ConfigReader.get("ios.device.name");
        options.setWdaLocalPort(ConfigReader.getInt("ios.wda.local.port"));

        if (!deviceName.isBlank()) {
            options.setDeviceName(deviceName);
        }

        String platformVersion = ConfigReader.get("ios.platform.version");

        if (!platformVersion.isBlank()) {
            options.setPlatformVersion(platformVersion);
        }
        return options;
    }
}
