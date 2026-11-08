package com.ui.automation.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.ui.automation.utils.CriteriaValidator;
import com.ui.automation.utils.TestDataReader;
import org.openqa.selenium.json.Json;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public class TestDataValidation {

    @Test
    public void testDataDebug(){
        JsonNode data = TestDataReader.load("login", Arrays.asList("valid username", "valid password", "valid date"));
    }

    @Test
    public void clientValidator(){
        Set<String> criteria =  new LinkedHashSet<>(
                Arrays.asList("valid username", "valid password", "valid date", "fkjalfjf"));
        CriteriaValidator.validate("login", criteria);
    }
}
