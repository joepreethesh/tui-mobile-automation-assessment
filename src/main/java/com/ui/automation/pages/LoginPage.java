package com.ui.automation.pages;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoginPage extends BasePage{

    private static final Logger LOGGER = LogManager.getLogger(LoginPage.class);

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"username_input_field\")")
    private WebElement usernameField;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"password_input_field\")")
    private WebElement passwordField;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"date_of_birth_field\")")
    private WebElement dateOfBirthField;

    @AndroidFindBy(accessibility =  "Calendar")
    private WebElement calendarIcon;

    @AndroidFindBy(accessibility = "Switch to text input mode")
    private WebElement editButton;

    @AndroidFindBy(xpath = "//*[@resource-id='date_of_birth_dialog']//android.widget.EditText")
    private WebElement dateInputField;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"date_of_birth_dialog_confirm_button\")")
    private WebElement confirmButton;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"login_form_submit_button\")")
    private WebElement submitButton;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"username_input_field_error\")")
    private WebElement userNameTextFieldError;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"password_input_field_error\")")
    private WebElement passwordTextFieldError;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"date_of_birth_field_error\")")
    private WebElement dateOfBirthTextFieldError;

    @AndroidFindBy(accessibility = "Show password")
    private WebElement eyeButton;

    public LoginPage(AppiumDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public boolean isLoginScreenDisplayed() {
        LOGGER.info("Verifying Login screen");
        boolean displayed = visible(usernameField);
        LOGGER.debug("Login screen displayed: {}", displayed);
        return displayed;
    }

    public void enterUsername(String value) {
        LOGGER.info("Entering username");
        type(usernameField, value);
    }

    public void enterPassword(String value) {
        LOGGER.info("Entering password");
        type(passwordField, value);
    }

    public void clickCalendarIcon() {
        LOGGER.debug("Opening date picker");
        click(calendarIcon);
    }

    public void clickEditButton() {
        LOGGER.debug("Switching to date text input mode");
        click(editButton);
    }

    public void enterLoginDetails(String username, String password, String date){
        LOGGER.info("Entering login details");
        if (!username.isEmpty()) {
            enterUsername(username);
        }else {
            LOGGER.debug("Username is empty. Skipping username entry");
        }
        if (!password.isEmpty()) {
            enterPassword(password);
        }else {
            LOGGER.debug("Password is empty. Skipping password entry");
        }
        if (!date.isEmpty()) {
            enterDateOfBirth(date);
        }else {
            LOGGER.debug("Date of birth is empty. Skipping date entry");
        }
    }

    public void login(String username, String password, String date) {
        LOGGER.info("Performing login operation");
        enterLoginDetails(username, password, date);
        clickSignIn();
    }

    public void enterDate(String value) {
        LOGGER.debug("Entering date into date input field");
        String date = value.replace("/", "");
        type(dateInputField, date);
        LOGGER.debug("Waiting for date confirmation button to be clickable");
        wait.until(ExpectedConditions.elementToBeClickable(confirmButton));
    }

    public void clickConfirmButton() {
        LOGGER.debug("Confirming date selection");
        click(confirmButton);
    }

    public void enterDateOfBirth(String value) {
        LOGGER.info("Entering date of birth");
        clickCalendarIcon();
        clickEditButton();
        enterDate(value);
        clickConfirmButton();
    }

    public void clickSignIn() {
        LOGGER.info("Clicking Submit button");
        click(submitButton);
    }

    public boolean isElementDisplayed(String elementName) {
        LOGGER.debug("Checking visibility of UI element: {}", elementName);
        WebElement element;
        switch (elementName.trim().toLowerCase()) {
            case "username text field":
                element = usernameField;
                break;
            case "password text field":
                element = passwordField;
                break;
            case "date of birth text field":
                element = dateOfBirthField;
                break;
            case "eye button":
                element = eyeButton;
                break;
            case "calendar icon":
                element = calendarIcon;
                break;
            case "submit button":
                element = submitButton;
                break;
            default:
                throw new IllegalArgumentException("Unknown UI element: " + elementName);
        }
        boolean displayed = visible(element);
        LOGGER.debug("UI element '{}' displayed: {}", elementName, displayed);
        return displayed;
    }

    public String getUsernameErrorMessage() {
        LOGGER.debug("Retrieving username validation message");
        return getText(userNameTextFieldError);
    }

    public String getPasswordErrorMessage() {
        LOGGER.debug("Retrieving password validation message");
        return getText(passwordTextFieldError);
    }

    public String getDateOfBirthErrorMessage() {
        LOGGER.debug("Retrieving date of birth validation message");
        return getText(dateOfBirthTextFieldError);
    }
}
