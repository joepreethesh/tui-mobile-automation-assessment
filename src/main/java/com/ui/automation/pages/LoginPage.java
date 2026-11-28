package com.ui.automation.pages;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage{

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
        return visible(usernameField);
    }

    public boolean isUsernameErrorDisplayed() {
        return visible(userNameTextFieldError);
    }

    public boolean isPasswordErrorDisplayed() {
        return visible(passwordTextFieldError);
    }

    public boolean isDateOfBirthErrorDisplayed() {
        return visible(dateOfBirthTextFieldError);
    }

    public void enterUsername(String value) {
        type(usernameField, value);
    }

    public void enterPassword(String value) {
        type(passwordField, value);
    }

    public void clickCalendarIcon() {
        click(calendarIcon);
    }

    public void clickEditButton() {
        click(editButton);
    }

    public void enterLoginDetails(String username, String password, String date){
        if (!username.isEmpty()) {
            enterUsername(username);
        }
        if (!password.isEmpty()) {
            enterPassword(password);
        }
        if (!date.isEmpty()) {
            enterDateOfBirth(date);
        }
    }

    public void login(String username, String password, String date) {
        enterLoginDetails(username, password, date);
        clickSignIn();
    }

    public void enterDate(String value) {
        String date = value.replace("/", "");
        type(dateInputField, date);
        wait.until(ExpectedConditions.elementToBeClickable(confirmButton));
    }

    public void clickConfirmButton() {
        click(confirmButton);
    }

    public void enterDateOfBirth(String value) {
        clickCalendarIcon();
        clickEditButton();
        enterDate(value);
        clickConfirmButton();
    }

    public void clickSignIn() {
        click(submitButton);
    }

    public boolean isElementDisplayed(String elementName) {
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
        return visible(element);
    }

    public String getUsernameErrorMessage() {
        return getText(userNameTextFieldError);
    }

    public String getPasswordErrorMessage() {
        return getText(passwordTextFieldError);
    }

    public String getDateOfBirthErrorMessage() {
        return getText(dateOfBirthTextFieldError);
    }
}
