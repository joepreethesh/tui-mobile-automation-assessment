## 1. Project Structure and Design Decisions

Java, Appium, Cucumber BDD, TestNG and Maven were selected because they are commonly used for mobile automation and provide support for reusable test code, parallel execution and CI integration.
The framework follows the Page Object Model (POM) design to separate application locators and page actions from test scenarios and assertions.
The framework is divided into the following components:

- **AppiumDriverManager:** Handles driver initialization, platform selection, execution target selection and driver cleanup.
- **AppiumCapability:** Maintains common capability settings for Android and iOS.
- **DeviceManager:** Allocates devices and separate ports for local parallel execution. Android uses UiAutomator2 system ports, while iOS uses WDA local ports and MJPEG server ports.
- **BasePage:** Contains common methods for clicking, entering text, retrieving text, waiting for elements and sending the application to the background.
- **LoginPage and HomePage:** Contain application-specific element locators and page actions.
- **Step Definitions:** Connect Cucumber feature steps with page methods and perform assertions.
- **Hooks:** Handle driver setup, cleanup, scenario logging and screenshot capture.
- **TestRunner:** Executes Cucumber scenarios using TestNG.
- **RetryAnalyzer:** Handles configurable retry attempts for failed scenarios.
- **TestDataReader:** Selects JSON test data by directly matching the criteria specified in the feature file.
- **ScenarioContext:** Shares test data between step definitions within the same scenario.
- **ConfigReader:** Reads configuration values and command-line overrides.
- **Jenkinsfile:** Defines the CI pipeline.

ThreadLocal is used to maintain separate Appium driver instances for execution threads. DeviceManager allocates a separate device to each active local parallel scenario. ScenarioContext maintains scenario-specific test data through Cucumber dependency injection.
The test data design was simplified by removing the separate criteria registry and validator. The feature file criteria are now matched directly against the selected JSON data file. Empty or duplicate criteria and missing or multiple matching records are rejected. This reduces maintenance when adding new test data, although there is no longer an independent list of allowed criteria.
The driver management, configuration, device allocation, common page actions, test data reader, hooks and reporting provide a reusable foundation. The Login and Home page objects, locators, feature files and application-specific steps must be adapted for other applications. The current page objects contain Android locators; they are not ready for iOS execution without further changes.

## 2. AI Tool Usage and Corrections

ChatGPT was used as a supporting tool during framework development, mainly for understanding concepts, reviewing code, implementation and troubleshooting errors.
The following AI-assisted implementations were reviewed and manually corrected based on application behaviour and framework reviews:

- **Text Entry:** The initial implementation used `mobile: type` without checking whether the required input field was focused. The Android method was updated to click the element and wait for focus before entering text. Android text entry was also separated from the iOS `sendKeys()` implementation.
- **Date of Birth Field:** The initial locator used an element instance number. After inspecting the application using Appium Inspector, the locator was replaced with an XPath based on the date picker dialog resource ID, and the fixed sleep was replaced with explicit waits. Following review feedback, a targeted stale element retry was added for the date picker's text input mode button rather than retrying every click.
- **Test Data and Assertions:** Duplicate login test data was removed, and `expectedScreen` and expected validation messages from JSON were used for assertions. The separate criteria registry was later removed, and assertions were added for the selected All tab and content availability after successful login.
- **Driver Management and Parallel Execution:** The initial ThreadLocal implementation did not handle separate device allocation. DeviceManager was added to assign separate devices and system ports. Android parallel execution was verified using a real device and an emulator. The device allocation design was later extended to include iOS ports and device-specific WDA derived data paths.
- **Retry Mechanism:** RetryAnalyzer was initially not connected to TestNG scenario execution. TestRunner was updated, and a scenario was intentionally failed to verify retry execution, screenshot capture and driver cleanup. RetryAnalyzer was later updated to identify the Cucumber scenario parameter without depending on a fixed parameter index.
- **Platform Reusability:** The Android-specific driver cast used for background execution was replaced with the common InteractsWithApps interface. Platform selection was standardized through ConfigReader.

AI suggestions were reviewed and updated wherever required. Android behaviour was checked using Appium Inspector, test execution, logs and generated reports. The targeted stale element recovery has not been independently demonstrated by reproducing the intermittent exception after the change. The iOS and cloud implementations have not been validated through actual execution.

## 3. Future Improvements
The current framework covers the five selected scenarios for the supplied application. Given more time, the following improvements could be considered.

### 3.1 Additional Test Coverage
Add more scenarios for different login input combinations, such as:

- Empty username with valid password and date of birth.
- Empty password with valid username and date of birth.
- Empty or invalid date of birth.
- Invalid login credentials, based on the application's expected behaviour.
- Password visibility functionality.

### 3.2 Improved Home Screen Validation
Currently, the Home screen scenarios verify tab selection and content availability. The validation could be extended to check whether the actual content belongs to the selected category.

### 3.3 Automated Appium Server Management
Currently, the local Appium server needs to be started manually before execution. Server startup could be automated, along with readiness checks and shutdown of the server started by the framework. This would reduce manual intervention during local and Jenkins execution.

### 3.4 Improve Parallel Execution and Reporting
Add device readiness and port availability checks, improve recovery from failed driver sessions and make initial failures and retry outcomes easier to identify in reports. Simultaneous Android and iOS execution could also be implemented through separate Jenkins stages.

### 4. Current Jenkins Implementation

Jenkins was selected because it supports parameterized pipelines, parallel stages, Maven execution and report archiving.
The current Jenkinsfile supports the following parameters:
- PLATFORM: Android or iOS.
- EXECUTION_TARGET: Local or cloud.
- TEST_TAGS: Execute all scenarios or selected scenarios.
- PARALLEL_ENABLED: Enable parallel device allocation.
- THREAD_COUNT: Number of execution threads.
- DEVICE_UDID: Device UDID for single-device execution.
- DEVICE_UDIDS: Comma-separated device UDIDs for local parallel execution.
- RETRY_COUNT: Number of retry attempts.

The pipeline contains five stages: Checkout, Parameter Validation, Environment Validation, Build and Test Execution.
After execution, Jenkins publishes TestNG results through the JUnit plugin and archives Cucumber reports, framework logs, test results and screenshots.
The current pipeline selects one platform per build. Local sequential and parallel Android execution have been tested. Local iOS parallel device allocation is implemented at the framework level but has not been tested on iOS devices. Cloud parallel execution is not supported by the current Jenkins parameter validation.


## 5. Test Scenario Selection and Rationale

These five scenarios were selected to cover the main application functionality and different types of mobile testing.

| Scenario | Reason for selection |
|---|---|
| Successful Login | Verifies the main application flow using valid credentials, Home screen availability, All tab selection and content availability. |
| Empty Login Fields | Verifies mandatory field validation, exact error messages and that the application remains on the Login screen. |
| Login Screen UI | Verifies the availability of required Login screen elements. |
| Home Screen Tabs | Verifies navigation, selected tab state and content availability under All, Hotels and Holidays. |
| Suspend and Resume | Verifies that the application returns to the Home screen after being moved to the background. |

There are three scenarios in `login.feature` and two scenarios in `home.feature`. The Home feature uses a Background section to load valid login data and complete login before each Home scenario. Background is a common precondition and is not counted as an additional scenario.
Successful Login and Home Screen Tabs are tagged as smoke tests because they cover the main login and content navigation flows. All five scenarios are tagged as regression tests.
Together, these scenarios cover positive testing, negative testing, UI validation, navigation and mobile application behaviour without adding unnecessary scenarios beyond the assessment scope.
