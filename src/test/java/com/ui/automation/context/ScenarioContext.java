package com.ui.automation.context;

import com.fasterxml.jackson.databind.JsonNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScenarioContext {

    private static final Logger LOGGER = LogManager.getLogger(ScenarioContext.class);
    private JsonNode testData;

    public void setTestData(JsonNode data) {
        this.testData = data;
        LOGGER.debug("Test data stored in scenario context");
    }

    public JsonNode getTestData() {
        if (testData == null) throw new IllegalStateException("Test data not loaded for this scenario");
        return testData;
    }

    public String getValue(String field) {
        JsonNode value = getTestData().get(field);
        if (value == null || value.isNull() || !value.isTextual()) {
            throw new IllegalArgumentException("Missing or invalid test data field: " + field);
        }
        return value.asText();
    }

    public void clear() {
        testData = null;
        LOGGER.debug("Scenario context cleared");
    }
}
