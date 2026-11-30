package com.ui.automation.drivermanager;

import com.ui.automation.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

public class DeviceManager {
    private static final Logger LOGGER = LogManager.getLogger(DeviceManager.class);
    private static final Queue<Device> AVAILABLE_DEVICES = new ArrayDeque<>();
    private static final Set<Device> ALLOCATED_DEVICES = new HashSet<>();
    private static boolean initialized = false;

    // 1. Device details
    public record Device(String udid, int port, Integer mjpegPort) {
    }

    // 2. Initialize device pool
    public static synchronized void initializeDevices() {
        if (initialized) {
            return;
        }
        String configuredDevices = ConfigReader.get("device.udids");
        String platform = ConfigReader.get("platform.name");
        int basePort = getBasePort();
        int threadCount = ConfigReader.getInt("thread.count");
        Integer mjpegBasePort = null;
        if ("iOS".equalsIgnoreCase(platform)) {
            mjpegBasePort = ConfigReader.getInt("ios.mjpeg.server.port");
        }
        if (configuredDevices.isBlank()) {
            throw new IllegalStateException(
                    "No devices configured for parallel execution");
        }
        String[] udids = configuredDevices.split(",", -1);
        Set<String> uniqueUdids = new HashSet<>();
        Queue<Device> devices = new ArrayDeque<>();

        // Validate thread count
        if (threadCount < 1 || threadCount > udids.length) {
            throw new IllegalStateException(
                    "Invalid thread count: " + threadCount
                            + ". Configured device count: " + udids.length
                            + ". Thread count must be between 1 and the configured device count.");
        }

        // Validate primary port range
        if (basePort < 1 ||
                basePort + (long) udids.length - 1 > 65535) {
            throw new IllegalStateException(
                    "Invalid device port range");
        }

        // Validate iOS MJPEG port range
        if (mjpegBasePort != null) {
            if (mjpegBasePort < 1 ||
                    mjpegBasePort + (long) udids.length - 1 > 65535) {
                throw new IllegalStateException(
                        "Invalid MJPEG port range");
            }
            if (basePort <= mjpegBasePort + (long) udids.length - 1 &&
                    mjpegBasePort <= basePort + (long) udids.length - 1) {
                throw new IllegalStateException(
                        "WDA and MJPEG port ranges must not overlap");
            }
        }

        // Configure devices and allocate unique ports
        for (int i = 0; i < udids.length; i++) {
            String udid = udids[i].trim();
            if (udid.isBlank() || !uniqueUdids.add(udid)) {
                throw new IllegalStateException(
                        "Empty or duplicate device UDID: " + udid);
            }
            Integer mjpegPort = null;
            if (mjpegBasePort != null) {
                mjpegPort = mjpegBasePort + i;
            }
            Device device = new Device(
                    udid, basePort + i, mjpegPort);
            devices.add(device);
            LOGGER.info(
                    "Configured device: {} | Port: {} | MJPEG port: {}", device.udid(), device.port(), device.mjpegPort());
        }
        AVAILABLE_DEVICES.addAll(devices);
        initialized = true;
        LOGGER.info("Device pool initialized with {} devices",
                AVAILABLE_DEVICES.size());
    }

    // 3. Allocate device
    public static synchronized Device acquireDevice() {
        initializeDevices();
        Device device = AVAILABLE_DEVICES.poll();
        if (device == null) {
            throw new IllegalStateException(
                    "No available devices for execution");
        }
        ALLOCATED_DEVICES.add(device);
        LOGGER.info("Device allocated: {} | Port: {} | MJPEG port: {}", device.udid(), device.port(), device.mjpegPort());
        return device;
    }

    // 4. Release device
    public static synchronized void releaseDevice(Device device) {
        if (device != null && ALLOCATED_DEVICES.remove(device)) {
            AVAILABLE_DEVICES.offer(device);
            LOGGER.info("Device released: {} | Port: {} | MJPEG port: {}", device.udid(), device.port(), device.mjpegPort());
        }
    }

    // 5. Get platform-specific base port
    private static int getBasePort() {
        String platform = ConfigReader.get("platform.name");
        if ("Android".equalsIgnoreCase(platform)) {
            return ConfigReader.getInt("android.system.port");
        } else if ("iOS".equalsIgnoreCase(platform)) {
            return ConfigReader.getInt("ios.wda.local.port");
        } else {
            throw new UnsupportedOperationException("Unsupported platform: " + platform);
        }
    }
}