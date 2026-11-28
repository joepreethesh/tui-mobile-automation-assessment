package com.ui.automation.stepdefinitions;

import com.fasterxml.jackson.databind.JsonNode;
import com.ui.automation.context.ScenarioContext;
import com.ui.automation.utils.TestDataReader;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TestDataSteps {

    private static final Logger LOGGER = LogManager.getLogger(TestDataSteps.class);

    private final ScenarioContext context;
    public TestDataSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("user loads {string} test data")
    public void userIsInScreen(String source, DataTable table) {
        LOGGER.info("Loading test data for source: {}", source);
        JsonNode data = TestDataReader.load(source, table.asList(String.class));
        context.setTestData(data);
        LOGGER.info("Test data loaded successfully for source: {}", source);
    }
}
