# DECISIONS.md
## 1. Why  Chose This Project Structure
Java, Appium, Cucumber BDD, TestNG and Maven tools are commonly used for mobile automation and are easy to maintain.

Followed the Page Object Model (POM) design to keep the framework organized and avoid writing all the automation code in one place.

The framework is divided into the following components:

- AppiumDriverManager: Handles driver initialization, platform selection, execution target selection and driver cleanup.
- AppiumCapability: Maintains common capability settings for Android and iOS.
- DeviceManager: Handles device allocation and system port assignment during parallel Android execution.
- BasePage: Contains common methods such as clicking, entering text, retrieving text and waiting for elements.
- LoginPage and HomePage: Contain element locators and actions related to their respective screens.
- Step Definitions: Connect Cucumber feature steps with page methods and perform assertions.
- Hooks: Handle driver setup, cleanup, scenario logging and screenshot capture.
- TestRunner: Executes Cucumber scenarios using TestNG.
- RetryAnalyzer: Handles retry attempts for failed scenarios.
- TestDataReader: Reads test data from JSON files based on the requested criteria.
- CriteriaValidator: Validates the criteria used for test data selection.
- ScenarioContext: Shares test data between step definitions within the same scenario.
- ConfigReader: Reads configuration values and command-line overrides.
- Jenkinsfile: Defines the CI pipeline.

## 2. Which Parts Used AI Tools For and Where had to Correct the Output

## 2. Which Parts I Used AI Tools For and Where I Had to Correct the Output
Used ChatGPT as a supporting tool during framework development, mainly for understanding concepts, reviewing code, implementation and troubleshooting errors.
Some areas where I used AI assistance and made corrections based on actual application behaviour are:

- **Text Entry:** The initial implementation used mobile: type without checking whether the required input field was focused. I updated the method to click the element and wait for focus before entering text.
- **Date of Birth Field:** The initial locator used an element instance number. After inspecting the application using Appium Inspector, I replaced it with an XPath based on the date picker dialog resource ID. I also replaced the fixed sleep with explicit waits.
- **Test Data and Assertions:** I removed duplicate login test data and updated the assertions to use expectedScreen and expected validation messages from the JSON file.
- **Driver Management and Parallel Execution:** The initial ThreadLocal implementation did not handle separate device allocation. I added DeviceManager to assign separate devices and system ports and verified the implementation using a real device and an emulator.
- **Retry Mechanism:** The RetryAnalyzer was initially not connected to TestNG scenario execution. I updated TestRunner and intentionally failed a scenario to verify retry execution, screenshot capture and driver cleanup.

AI suggestions were reviewed and updated wherever required. The final implementation was validated using Appium Inspector, actual test execution, execution logs and generated reports.


## 3. What Would Add Given More Time

The current framework covers the main functionality available in the application.
Given more time, would consider the following improvements.

### 3.1 Additional Test Coverage
Add more scenarios for different login input combinations, such as:
- Empty username/password with valid username/password and date of birth.
- Empty/Invlaid date of birth.
- Password visibility functionality.

### 3.2 Improved Home Screen Validation
Currently, the Home screen scenarios verify tab selection and content availability.
I would extend the validation to check the actual content displayed under each tab.

### Automated Appium Server Management
Currently, the Appium server needs to be started manually before test execution.
I would improve the framework to automatically start the Appium server, check whether it is ready before executing the tests and stop it after execution is completed.
This would reduce manual intervention and make both local and Jenkins execution easier.

## 4. How to Run Tests in CI with Parallel Execution Across Android and iOS
I selected Jenkins for CI execution because it supports parameterized pipelines, Maven execution, parallel stages and report archiving.
### 4.1 Current Jenkins Implementation
The current project contains a Jenkinsfile with the following parameters:
- PLATFORM: Android or iOS.
- EXECUTION_TARGET: Local or cloud.
- TEST_TAGS: Execute all scenarios or selected scenarios.
- PARALLEL_ENABLED: Enable parallel device allocation.
- THREAD_COUNT: Number of execution threads.
- DEVICE_UDID: Device UDID for sequential execution.
- DEVICE_UDIDS: Comma-separated device UDIDs for parallel execution.
- RETRY_COUNT: Number of retry attempts.
The pipeline contains the following stages:
1. Checkout
2. Parameter Validation
3. Environment Validation
4. Build
5. Test Execution
After execution, Jenkins publishes the TestNG results and archives the Cucumber reports, framework logs, execution results and screenshots.

## 5. Why I Selected These Five Test Scenarios
I selected these five scenarios to cover the main application functionality and different types of testing.
1. Successful Login – To verify the main application flow using valid login details.
2. Empty Login Fields – To verify mandatory field validation and error messages.
3. Login Screen UI – To verify the availability of required UI elements.
4. Home Screen Tabs – To verify tab navigation, selection and content availability.
5. Suspend and Resume – To verify that the application returns to the Home screen after being moved to the background.
These scenarios provide coverage of positive testing, negative testing, UI validation, navigation and mobile application behaviour.
