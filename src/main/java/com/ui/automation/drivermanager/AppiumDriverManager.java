package com.ui.automation.drivermanager;

import com.ui.automation.utils.ConfigReader;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AppiumDriverManager {

    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<DeviceManager.Device> ALLOCATED_DEVICE = new ThreadLocal<>();
    private static final Logger LOGGER = LogManager.getLogger(AppiumDriverManager.class);

    public static AppiumDriver getDriver() {
        return DRIVER.get();
    }

    public static void initializeDriver() {
        LOGGER.info("Starting Appium driver initialization");
        try {
            if (DRIVER.get() != null) {
                throw new IllegalStateException("Driver already initialized");
            }
            String platform = getPlatform();
            if ("Android".equalsIgnoreCase(platform)) {
                initializeAndroidDriver();
            } else if ("iOS".equalsIgnoreCase(platform)) {
                initializeIOSDriver();
            } else {
                throw new UnsupportedOperationException("Unsupported platform: " + platform);
            }
            LOGGER.info("Appium driver initialized successfully");
            LOGGER.debug("Appium session ID: {}", DRIVER.get().getSessionId());
        } catch (RuntimeException e) {
            LOGGER.error("Appium driver initialization failed", e);
            if (DRIVER.get() == null) {
                releaseAllocatedDevice();
            }
            throw e;
        }
    }

    // 1. Get platform from Maven or config.properties
    private static String getPlatform() {
        return ConfigReader.get("platform.name");
    }

    // 2. Initialize Android driver
    private static void initializeAndroidDriver() {
        LOGGER.info("Initializing Android driver");

        UiAutomator2Options options = AppiumCapability.getAndroidOptions();
        String url = getServerUrl();

        if (isCloudExecution()) {
            LOGGER.info("Configuring Android cloud execution");
            options.setApp(getCloudAppId());

        } else {
            String appPath = ConfigReader.get("app.path");
            String appPackage = ConfigReader.get("app.package");
            String appActivity = ConfigReader.get("app.activity");

            if (ConfigReader.getBoolean("parallel.enabled")) {

                DeviceManager.Device device = DeviceManager.acquireDevice();
                ALLOCATED_DEVICE.set(device);

                options.setUdid(device.udid());
                options.setSystemPort(device.port());

                LOGGER.info("Parallel execution on device: {} | System port: {}", device.udid(), device.port());

            } else {
                String udid = getDeviceUdid();
                if (!udid.isBlank()) {
                    options.setUdid(udid);
                    LOGGER.info("Executing on device UDID: {}", udid);
                } else {
                    LOGGER.warn("No UDID specified. Appium will select " + "the connected Android device.");
                }
                options.setSystemPort(ConfigReader.getInt("android.system.port"));
            }

            if (!appPath.isBlank()) {
                options.setApp(getLocalAppPath("app.path"));
            } else if (!appPackage.isBlank() && !appActivity.isBlank()) {
                options.setAppPackage(appPackage);
                options.setAppActivity(appActivity);
            } else {
                throw new IllegalStateException("Android application path or package and activity must be configured");
            }
        }

        try {
            LOGGER.debug("Connecting to Appium server");
            DRIVER.set(new AndroidDriver(URI.create(url).toURL(), options));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize Android driver", e);
        }
    }

    // 3. Initialize iOS driver
    private static void initializeIOSDriver() {
        LOGGER.info("Initializing iOS driver");
        XCUITestOptions options = AppiumCapability.getIOSOptions();
        String url = getServerUrl();
        if (isCloudExecution()) {
            LOGGER.info("Configuring iOS cloud execution");
            options.setApp(getCloudAppId());
        } else {
            String appPath = ConfigReader.get("ios.app.path");
            String bundleId = ConfigReader.get("ios.bundle.id");
            if (ConfigReader.getBoolean("parallel.enabled")) {
                DeviceManager.Device device = DeviceManager.acquireDevice();
                ALLOCATED_DEVICE.set(device);
                options.setUdid(device.udid());
                options.setWdaLocalPort(device.port());
                options.setMjpegServerPort(device.mjpegPort());
                String derivedDataPath = Path.of(ConfigReader.get("ios.derived.data.path"), device.udid()).toAbsolutePath().normalize().toString();
                options.setDerivedDataPath(derivedDataPath);
                LOGGER.info("Parallel execution on device: {} | WDA local port: {} | MJPEG port: {}",
                        device.udid(), device.port(), device.mjpegPort());
                LOGGER.debug("WDA derived data path: {}", derivedDataPath);
            } else {
                String udid = getDeviceUdid();
                if (udid.isBlank() || "auto".equalsIgnoreCase(udid)) {
                    options.setUdid("auto");
                    LOGGER.info("Automatically detecting connected iOS device");
                } else {
                    options.setUdid(udid);
                    LOGGER.info("Executing on iOS device UDID: {}", udid);
                }
                options.setWdaLocalPort(ConfigReader.getInt("ios.wda.local.port"));
                options.setMjpegServerPort(ConfigReader.getInt("ios.mjpeg.server.port"));
            }
            if (!appPath.isBlank()) {
                options.setApp(getLocalAppPath("ios.app.path"));
            } else if (!bundleId.isBlank()) {
                options.setBundleId(bundleId);
            } else {
                throw new IllegalStateException("iOS application path or bundle ID must be configured");
            }
        }
        try {
            LOGGER.debug("Connecting to Appium server");
            DRIVER.set(new IOSDriver(URI.create(url).toURL(), options));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize iOS driver", e);
        }
    }

    // 4. Get device UDID
    private static String getDeviceUdid() {
        return ConfigReader.get("device.udid");
    }

    // 5. Get Appium server URL
    private static String getServerUrl() {
        String target = ConfigReader.get("execution.target");
        LOGGER.info("Execution target: {}", target);
        if ("local".equalsIgnoreCase(target)) {
            return ConfigReader.get("appium.server.url");
        } else if ("cloud".equalsIgnoreCase(target)) {
            String cloudUrl = ConfigReader.get("cloud.url");
            if (cloudUrl.isBlank()) {
                throw new IllegalStateException("Cloud server URL must be configured");
            }
            return cloudUrl;
        } else {
            throw new IllegalArgumentException("Unknown execution.target: " + target);
        }
    }

    // 6. Validate local application path
    private static String getLocalAppPath(String configKey) {
        String appPath = ConfigReader.get(configKey);
        if (appPath.isBlank()) {
            throw new IllegalStateException("Application path is not configured: " + configKey);
        }
        Path path = Path.of(appPath).toAbsolutePath().normalize();
        LOGGER.debug("Application path: {}", path);
        if (!Files.exists(path)) {
            throw new IllegalStateException("Application not found: " + path);
        }
        return path.toString();
    }

    // 7. Terminate driver
    public static void quitDriver() {
        AppiumDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                LOGGER.info("Terminating Appium driver");
                driver.quit();
                LOGGER.info("Appium driver terminated successfully");
            } else {
                LOGGER.debug("No active Appium driver to terminate");
            }
            releaseAllocatedDevice();
        } catch (RuntimeException e) {
            LOGGER.error("Failed to terminate Appium driver", e);
            throw e;
        } finally {
            DRIVER.remove();
            ALLOCATED_DEVICE.remove();
            LOGGER.debug("Driver removed from ThreadLocal");
        }
    }

    private static boolean isCloudExecution() {
        return "cloud".equalsIgnoreCase(ConfigReader.get("execution.target"));
    }

    private static String getCloudAppId() {
        String cloudAppId = ConfigReader.get("cloud.app.id");
        if (cloudAppId.isBlank()) {
            throw new IllegalStateException("Cloud application ID must be configured");
        }
        return cloudAppId;
    }

    // Release allocated device
    private static void releaseAllocatedDevice() {
        DeviceManager.Device device = ALLOCATED_DEVICE.get();
        try {
            if (device != null) {
                DeviceManager.releaseDevice(device);
            }
        } finally {
            ALLOCATED_DEVICE.remove();
        }
    }
}
