package com.ui.automation.stepdefinitions;

import com.ui.automation.drivermanager.AppiumDriverManager;
import com.ui.automation.context.ScenarioContext;
import com.ui.automation.pages.HomePage;
import com.ui.automation.pages.LoginPage;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoginSteps {

    private static final Logger LOGGER = LogManager.getLogger(LoginSteps.class);

    LoginPage loginPage = new LoginPage(AppiumDriverManager.getDriver());
    HomePage homePage = new HomePage(AppiumDriverManager.getDriver());
    private final ScenarioContext context;

    public LoginSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("user enters login details")
    public void userEntersLoginDetails() {
        loginPage.enterLoginDetails(context.getValue("username"), context.getValue("password"),
                context.getValue("date"));
    }

    @Given("user logs in with the loaded credentials")
    public void userLogsInWithLoadedCredentials() {
        loginPage.login(context.getValue("username"), context.getValue("password"),
                context.getValue("date"));
        verifyExpectedScreen();
    }

    @Given("the app is launched")
    public void appIsLaunched() {
        Assert.assertTrue(loginPage.isLoginScreenDisplayed(), "Login screen is not displayed");
        LOGGER.info("Application launched and Login screen verified successfully");
    }

    @When("user clicks Submit button")
    public void userClickSubmitButton() {
        loginPage.clickSignIn();
    }

    @Then("user sees the expected error messages")
    public void verifyErrorMessages() {
        LOGGER.info("Verifying expected login validation messages");
        Assert.assertEquals(loginPage.getUsernameErrorMessage(), context.getValue("expectedUsernameError"),
                "Username error message mismatch");
        LOGGER.info("Username error message verified successfully");

        Assert.assertEquals(loginPage.getPasswordErrorMessage(), context.getValue("expectedPasswordError"),
                "Password error message mismatch");
        LOGGER.info("Password error message verified successfully");

        Assert.assertEquals(loginPage.getDateOfBirthErrorMessage(), context.getValue("expectedDateOfBirthError"),
                "Date of birth error message mismatch");
        LOGGER.info("Date of birth error message verified successfully");

        LOGGER.info("All expected login validation messages verified successfully");
    }

    @Then("user sees the expected screen")
    public void verifyExpectedScreen() {
        String expectedScreen = context.getValue("expectedScreen");
        LOGGER.info("Verifying expected screen: {}", expectedScreen);
        switch (expectedScreen.trim().toLowerCase()) {
            case "home":
                Assert.assertTrue(homePage.isHomeScreenDisplayed(), "Expected Home screen is not displayed");
                break;
            case "login":
                Assert.assertTrue(loginPage.isLoginScreenDisplayed(), "Expected Login screen is not displayed");
                break;
            default: throw new IllegalArgumentException("Unsupported expected screen: " + expectedScreen);
        }
        LOGGER.info("Expected {} screen verified successfully", expectedScreen);
    }

    @Then("user verifies the following UI elements are displayed")
    public void verifyLoginUIElements(DataTable table) {
        List<String> elements = table.asList(String.class);
        LOGGER.info("Verifying Login screen UI elements: {}", elements);
        for (String element : elements) {
            Assert.assertTrue(loginPage.isElementDisplayed(element), "UI element is not displayed: " + element);
            LOGGER.info("Verified UI element: {}", element);
        }
        LOGGER.info("All specified Login screen UI elements verified successfully");
    }
}
