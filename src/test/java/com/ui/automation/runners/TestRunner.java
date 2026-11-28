package com.ui.automation.runners;

import com.ui.automation.retry.RetryAnalyzer;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;
import org.testng.annotations.Test;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.ui.automation.stepdefinitions", "com.ui.automation.hooks"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {
        @Override
        @Test(
                groups = "cucumber",
                description = "Runs cucumber scenario",
                dataProvider = "scenarios",
                retryAnalyzer = RetryAnalyzer.class
        )
        public void runScenario(PickleWrapper pickleWrapper, FeatureWrapper featureWrapper){
                super.runScenario(pickleWrapper, featureWrapper);
        }
}
