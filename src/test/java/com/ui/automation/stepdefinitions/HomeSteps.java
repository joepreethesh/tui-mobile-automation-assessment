package com.ui.automation.stepdefinitions;

import com.ui.automation.drivermanager.AppiumDriverManager;
import com.ui.automation.pages.HomePage;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class HomeSteps {
    private static final Logger LOGGER = LogManager.getLogger(HomeSteps.class);
    private final HomePage homePage = new HomePage(AppiumDriverManager.getDriver());

    @Then("user verifies content is seen under the following tabs")
    public void verifyHomeTabs(DataTable dataTable) {
        List<String> tabs = dataTable.asList(String.class);
        LOGGER.info("Verifying content under tabs: {}", tabs);
        for (String tab : tabs) {
            homePage.selectTab(tab);
            verifyTabSelected(tab);
            verifyContentDisplayed();
        }
        LOGGER.info("Content visibility verified under all specified tabs");
    }

    @When("user sends the application to background for {int} seconds")
    public void userBackgroundsApplication(int seconds) {
        homePage.suspendAndResumeApp(seconds);
    }

    @Then("user sees Home screen")
    public void userSeesHomeScreen() {
        Assert.assertTrue(homePage.isHomeScreenDisplayed(), "Home screen is not displayed");
        LOGGER.info("Home screen verification successful");
    }

    @Then("user sees {string} tab selected")
    public void verifyTabSelected(String tab) {
        Assert.assertTrue(homePage.isTabSelected(tab), "Tab is not selected: " + tab);
        LOGGER.info("{} tab selection verified successfully", tab);
    }

    @Then("user sees content cards displayed")
    public void verifyContentDisplayed() {
        Assert.assertTrue(homePage.isContentDisplayed(), "Content cards are not displayed");
        LOGGER.info("Content cards visibility verified successfully");
    }
}
