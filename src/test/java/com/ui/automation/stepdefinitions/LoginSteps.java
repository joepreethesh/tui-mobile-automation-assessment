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

public class LoginSteps {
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
    }

    @When("user clicks Submit button")
    public void userClickSubmitButton() {
        loginPage.clickSignIn();
    }

    @Then("user sees the expected error messages")
    public void verifyErrorMessages() {
        Assert.assertEquals(loginPage.getUsernameErrorMessage(), context.getValue("expectedUsernameError"),
                "Username error message mismatch");
        Assert.assertEquals(loginPage.getPasswordErrorMessage(), context.getValue("expectedPasswordError"),
                "Password error message mismatch");
        Assert.assertEquals(loginPage.getDateOfBirthErrorMessage(), context.getValue("expectedDateOfBirthError"),
                "Date of birth error message mismatch");
    }

    @Then("user sees the expected screen")
    public void verifyExpectedScreen() {
        String expectedScreen = context.getValue("expectedScreen");
        switch (expectedScreen.trim().toLowerCase()) {
            case "home":
                Assert.assertTrue(homePage.isHomeScreenDisplayed(), "Expected Home screen is not displayed");
                break;
            case "login":
                Assert.assertTrue(loginPage.isLoginScreenDisplayed(), "Expected Login screen is not displayed");
                break;
            default: throw new IllegalArgumentException("Unsupported expected screen: " + expectedScreen);
        }
    }

    @Then("user verifies the following UI elements are displayed")
    public void verifyLoginUIElements(DataTable table) {
        List<String> elements = table.asList(String.class);
        for (String element : elements) {
            Assert.assertTrue(loginPage.isElementDisplayed(element), "UI element is not displayed: " + element);
            System.out.println("Verified UI element: " + element);
        }
    }
}
