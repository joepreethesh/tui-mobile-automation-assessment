package com.ui.automation.pages;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HomePage extends BasePage{

    private static final Logger LOGGER = LogManager.getLogger(HomePage.class);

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
        LOGGER.info("Verifying Home screen");
        boolean displayed = visible(homeScreenRoot) && visible(allTab) && visible(hotelsTab) && visible(holidaysTab);
        LOGGER.debug("Home screen displayed: {}", displayed);
        return displayed;
    }

    public void selectTab(String tabName) {
        LOGGER.info("Selecting {} tab", tabName);
        WebElement tab = getTabElement(tabName);
        if (!tab.isSelected()) {
            click(tab);
        } else {
            LOGGER.debug("{} tab is already selected", tabName);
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
        LOGGER.debug("Checking content card visibility");
        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(contentCards));
            LOGGER.debug("Content cards are visible");
            return true;
        } catch (TimeoutException e) {
            LOGGER.debug("Content cards are not visible within the configured timeout");
            return false;
        }
    }

    public void suspendAndResumeApp(int seconds) {
        backgroundApp(seconds);
    }

    public boolean isTabSelected(String tabName) {
        LOGGER.debug("Verifying whether {} tab is selected", tabName);
        WebElement tab = getTabElement(tabName);
        try {
            boolean selected = wait.until(ExpectedConditions.elementToBeSelected(tab));
            LOGGER.debug("{} tab selected: {}", tabName, selected);
            return selected;
        } catch (TimeoutException e) {
            LOGGER.debug("{} tab was not selected within the configured timeout", tabName);
            return false;
        }
    }
}
