Feature: Home screen functionality

  Background:
    Given the app is launched
    And user loads "login" test data
      | valid username |
      | valid password |
      | valid date     |
    And user logs in with the loaded credentials

  @smoke @regression @home
  Scenario: Verify content is displayed under all Home screen tabs
    Then user verifies content is seen under the following tabs
      | All      |
      | Hotels   |
      | Holidays |

  @regression @home
  Scenario: Verify app remains on Home screen after suspend and resume
    When user sends the application to background for 5 seconds
    Then user sees Home screen