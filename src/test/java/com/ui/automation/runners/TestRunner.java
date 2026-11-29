package com.ui.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import com.ui.automation.retry.RetryAnalyzer;
import com.ui.automation.utils.ConfigReader;
import org.testng.annotations.DataProvider;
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
        @DataProvider(parallel = true)
        public Object[][] scenarios() {
                validateExecutionConfiguration();
                return super.scenarios();
        }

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

        private void validateExecutionConfiguration() {
                int threadCount = ConfigReader.getInt("thread.count");
                boolean parallelEnabled = ConfigReader.getBoolean("parallel.enabled");
                if (threadCount < 1) {
                        throw new IllegalArgumentException("Thread count must be at least 1");
                }
                if (!parallelEnabled && threadCount > 1) {
                        throw new IllegalArgumentException("Parallel execution must be enabled when thread count is greater than 1");

                }
        }
}
