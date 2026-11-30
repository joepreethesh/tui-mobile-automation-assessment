Feature: Login functionality

  @smoke @regression @login
  Scenario: Verify Home screen is displayed on logging in with valid credentials
    Given the app is launched
    And user loads "login" test data
      | valid username |
      | valid password |
      | valid date     |
    When user enters login details
    And user clicks Submit button
    Then user sees the expected screen
    And user sees "All" tab selected
    And user sees content cards displayed

  @negative @regression @login
  Scenario: Verify validation error when submitting empty login fields
    Given the app is launched
    And user loads "login" test data
      | empty username |
      | empty password |
      | empty date     |
    When user enters login details
    And user clicks Submit button
    Then user sees the expected error messages
    And user sees the expected screen

  @ui @regression @login
  Scenario: Verify the UI elements in the Login screen
    Given the app is launched
    Then user verifies the following UI elements are displayed
      | Username text field      |
      | Password text field      |
      | Date of birth text field |
      | Eye button               |
      | Calendar icon            |
      | Submit button            |