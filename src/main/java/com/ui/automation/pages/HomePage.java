package com.ui.automation.pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class HomePage extends BasePage{

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"search_result_screen_root\")")
    private WebElement homeScreenRoot;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"top_app_bar_all_tab\")")
    private WebElement allTab;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"top_app_bar_hotels_tab\")")
    private WebElement hotelsTab;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceId(\"top_app_bar_holidays_tab\")")
    private WebElement holidaysTab;

    @AndroidFindBy(uiAutomator = "new UiSelector().resourceIdMatches(\"content_card_root_[0-9]+\")")
    private List<WebElement> contentCards;


    public HomePage(AppiumDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public boolean isHomeScreenDisplayed() {
        return visible(homeScreenRoot) && visible(allTab) && visible(hotelsTab) && visible(holidaysTab);
    }

    public void selectTab(String tabName) {
        WebElement tab = getTabElement(tabName);
        if (!tab.isSelected()) {
            click(tab);
        }
    }

    private WebElement getTabElement(String tabName) {
        switch (tabName.trim().toLowerCase()) {
            case "all":
                return allTab;
            case "hotels":
                return hotelsTab;
            case "holidays":
                return holidaysTab;
            default:
                throw new IllegalArgumentException("Invalid tab: " + tabName);
        }
    }

    public boolean isContentDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(contentCards));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void suspendAndResumeApp(int seconds) {
        backgroundApp(seconds);
    }

    public boolean isTabSelected(String tabName) {
        WebElement tab = getTabElement(tabName);
        try {
            return wait.until(ExpectedConditions.elementToBeSelected(tab));
        } catch (TimeoutException e) {
            return false;
        }
    }
}
