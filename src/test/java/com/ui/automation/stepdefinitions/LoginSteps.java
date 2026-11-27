package com.ui.automation.stepdefinitions;

import com.ui.automation.drivermanager.AppiumDriverManager;
import com.ui.automation.pages.HomePage;
import com.ui.automation.pages.LoginPage;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;
import java.util.Map;

public class LoginSteps {
    LoginPage loginPage = new LoginPage(AppiumDriverManager.getDriver());
    HomePage homePage = new HomePage(AppiumDriverManager.getDriver());

    @Given("the app is launched")
    public void appIsLaunched() {
        Assert.assertTrue(loginPage.isLoginScreenDisplayed(), "Login screen is not displayed");
    }

    @When("user clicks Submit button")
    public void userClickSubmitButton() {
        loginPage.clickSignIn();
    }

    @Then("user sees the following error messages")
    public void verifyErrorMessages(DataTable dataTable) {
        Map<String, String> expectedErrors = dataTable.asMap(String.class, String.class);
        Assert.assertEquals(loginPage.getUsernameErrorMessage(), expectedErrors.get("Username"), "Username error message mismatch");
        Assert.assertEquals(loginPage.getPasswordErrorMessage(), expectedErrors.get("Password"), "Password error message mismatch");
        Assert.assertEquals(loginPage.getDateOfBirthErrorMessage(), expectedErrors.get("Date of birth"), "Date of birth error message mismatch");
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
