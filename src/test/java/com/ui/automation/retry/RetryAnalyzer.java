package com.ui.automation.retry;

import org.testng.IRetryAnalyzer;
import com.ui.automation.utils.ConfigReader;
import io.cucumber.testng.PickleWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;

import java.util.HashMap;
import java.util.Map;

public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOGGER = LogManager.getLogger(RetryAnalyzer.class);
    private final int maxRetryCount = ConfigReader.getInt("retry.count");
    private final Map<String, Integer> retryCounts = new HashMap<>();
    PickleWrapper pickleWrapper = null;

    @Override
    public synchronized boolean retry(ITestResult result) {
        if (maxRetryCount < 0) {
            throw new IllegalArgumentException("Retry count cannot be negative");
        }

        Object[] parameters = result.getParameters();

        if (parameters != null) {
            for (Object parameter : parameters) {
                if (parameter instanceof PickleWrapper) {
                    pickleWrapper = (PickleWrapper) parameter;
                    break;
                }
            }
        }

        if (pickleWrapper == null) {
            LOGGER.warn("Retry skipped: Cucumber scenario parameter not found");
            return false;
        }

        PickleWrapper pickleWrapper = (PickleWrapper) result.getParameters()[0];
        String scenarioName = pickleWrapper.getPickle().getName();
        String scenarioKey = pickleWrapper.getPickle().getUri().toString() + ":" + pickleWrapper.getPickle().getLine();
        int retryCount = retryCounts.getOrDefault(scenarioKey, 0);
        if (retryCount < maxRetryCount) {
            retryCount++;
            retryCounts.put(scenarioKey, retryCount);
            LOGGER.warn("Retrying scenario: {} | Retry attempt: {}/{}", scenarioName, retryCount, maxRetryCount);
            return true;
        }
        retryCounts.remove(scenarioKey);
        LOGGER.error("No retries remaining for scenario: {}", scenarioName);
        return false;
    }
}
