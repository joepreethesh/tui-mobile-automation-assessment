package com.ui.automation.stepdefinitions;

import com.fasterxml.jackson.databind.JsonNode;
import com.ui.automation.context.ScenarioContext;
import com.ui.automation.utils.TestDataReader;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;

public class TestDataSteps {

    private final ScenarioContext context;
    public TestDataSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("user loads {string} test data")
    public void userIsInScreen(String source, DataTable table) {
        JsonNode data = TestDataReader.load(source, table.asList(String.class));
        context.setTestData(data);
    }
}
