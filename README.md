# TUI Mobile Automation Assessment

## 1. About the Project
This project is created to automate the TUI Challenge Android application using Appium, Java, Cucumber BDD, TestNG and Maven.
The framework follows the Page Object Model (POM) design, where element locators and page actions are maintained in the respective page classes.
Test data is maintained in separate JSON files so that input values and expected results can be updated without changing the test scripts.
The project contains five automated test scenarios covering Login and Home screen functionality.
The framework supports device selection, parallel Android execution, retry handling, logging, screenshot capture and Jenkins execution. Common framework components are designed for reuse across applications. Android and iOS driver initialization and local parallel device allocation are implemented, but only Android execution has been validated.

## 2. Tools and Technologies

- Java 21
- Appium 2.19.0
- UiAutomator2
- Selenium
- Cucumber BDD
- TestNG
- Maven
- Jackson for JSON test data
- Log4j2 for logging
- Android Studio and Android SDK
- Appium Inspector
- Jenkins
- Git and GitHub
- Android Emulator / Real Android Device

## 3. Prerequisites
Before running the tests, make sure the following are installed:
1. Java JDK 21
2. Maven
3. Node.js and npm
4. Appium
5. Android Studio and Android SDK
6. Appium UiAutomator2 driver
7. Android emulator or real Android device
8. Git
   Make sure JAVA_HOME and ANDROID_HOME are configured correctly.
   Add the Java, Maven and Android SDK platform-tools directories to the system PATH as required.
   Check the installations using the following commands:

```bash
java -version
mvn -version
node -v
npm -v
appium -v
adb version
git --version
```
Install Appium if it is not already installed:
```bash
npm install -g appium@2.19.0
```
Check the installed Appium drivers:
```bash
appium driver list --installed
```
The UiAutomator2 driver version used during testing is 3.7.8.
Install the driver if it is not already installed:
```bash
appium driver install uiautomator2@3.7.8
```

For a real Android device, enable Developer Options and USB Debugging.
Jenkins is required only when running the tests through the CI pipeline.

## 4. Clone the Project
Open the terminal and run:

```bash
git clone https://github.com/joepreethesh/tui-mobile-automation-assessment.git
```

Go to the project folder:
```bash
cd tui-mobile-automation-assessment
```

The framework changes are maintained in the development branch during development.
```bash
git checkout development
```

Make sure the TUIChallengeApp.apk file is available in the apps folder.
```text
apps/TUIChallengeApp.apk
```

## 5. APK Inspection
Before starting automation, the APK can be inspected using the AAPT tool available in the Android SDK build-tools directory.

Run the following command from the project folder:
```bash
aapt dump badging apps/TUIChallengeApp.apk
```

If AAPT is not available in the system PATH, use the complete path to the executable.
Example for Windows:
```cmd
"%ANDROID_HOME%\build-tools\35.0.0\aapt.exe" dump badging apps\TUIChallengeApp.apk
```

The APK inspection output is available under:
```text
execution-evidence/apk-and-device-inspection/
```

## 6. Connect an Android Device

### 6.1 Real Android Device

1. Enable Developer Options on the Android device.
2. Enable USB Debugging.
3. Connect the device to the computer using a USB cable.
4. Accept the USB Debugging permission on the device.

Check the connected devices:
```bash
adb devices -l
```

The device status should be displayed as device.
If the status is unauthorized, unlock the device and accept the USB Debugging permission.

### 6.2 Android Emulator
An Android emulator can be created using Android Studio.

1. Open Android Studio.
2. Open Device Manager.
3. Create a virtual device.
4. Select a compatible Android system image.
5. Start the emulator.
6. Wait until the emulator is fully loaded.

Verify the connection:
```bash
adb devices
```

Example output:
```text
List of devices attached
emulator-5554    device
```

## 7. Project Configuration
Open the following file:
```text
src/test/resources/config/config.properties
```

The main configuration values are:
```properties
execution.target=local
platform.name=Android

device.name=AndroidDevice
device.udid=
platform.version=
automation.name=UiAutomator2

app.path=apps/TUIChallengeApp.apk
app.package=com.tui.qa.challenge
app.activity=com.tui.qa.challenge.MainActivity
android.system.port=8200

ios.device.name=
ios.platform.version=
ios.automation.name=XCUITest
ios.app.path=
ios.bundle.id=
ios.wda.local.port=8100
ios.mjpeg.server.port=9100
ios.derived.data.path=target/wda

app.noReset=false
app.fullReset=false

appium.server.url=http://127.0.0.1:4723

explicit.wait=20
new.command.timeout=120

screenshot.on.failure=true
screenshot.on.success=true

retry.count=1

parallel.enabled=false
thread.count=1
device.udids=

cloud.url=
cloud.app.id=
```

### 7.1 Configuration Properties

| Property | Description                                     |
|---|-------------------------------------------------|
| execution.target | Selects local or cloud execution                |
| platform.name | Selects Android or iOS                          |
| device.name | Name of the device                              |
| device.udid | UDID for single-device Android or iOS execution |
| platform.version | Android platform version                        |
| automation.name | Appium automation driver                        |
| app.path | Path to the application file                    |
| app.package | Android application package                     |
| app.activity | Android launch activity                         |
| android.system.port | System port used by UiAutomator2                |
| ios.device.name | iOS device name |
| ios.platform.version | iOS platform version |
| ios.automation.name | iOS automation driver |
| ios.app.path | Path to compatible iOS application |
| ios.bundle.id | Installed iOS application bundle ID |
| ios.wda.local.port | Base WebDriverAgent local port |
| ios.mjpeg.server.port | Base iOS MJPEG server port |
| ios.derived.data.path | Base directory for parallel WDA derived data |
| app.noReset | Controls application reset behaviour            |
| app.fullReset | Controls full application reset                 |
| appium.server.url | Local Appium server URL                         |
| explicit.wait | Explicit wait duration in seconds               |
| new.command.timeout | Appium command timeout in seconds               |
| screenshot.on.failure | Enables failure screenshots                     |
| screenshot.on.success | Enables successful scenario screenshots         |
| retry.count | Number of retry attempts                        |
| parallel.enabled | Enables parallel device allocation              |
| thread.count | Number of execution threads                     |
| device.udids | Comma-separated device UDIDs                    |
| cloud.url | Cloud Appium server URL                         |
| cloud.app.id | Application identifier on the cloud platform    |

Non-blank Maven system properties override configuration file values. Boolean and integer settings are validated when read. Device UDIDs are left blank in the repository and supplied for the execution environment.

For example:
```bash
mvn clean test "-Ddevice.udid=DEVICE_ID"
```
The command-line device.udid value takes priority over the value in the configuration file. The same property is used for
both Android and iOS single-device execution. If only one Android device is connected, the UDID can be left empty.
When multiple devices are connected, specify the required device UDID.

## 8. Start Appium Server
Open a separate terminal and start Appium:
```bash
appium
```

The local server URL is:
```text
http://127.0.0.1:4723
```

The server status can be checked by opening the following URL in a browser:
```text
http://127.0.0.1:4723/status
```

Check that the server is ready before starting the execution.
Keep the Appium server running during test execution.

To save the Appium server logs:
```bash
appium --log-timestamp --log-no-colors --log appium-server.log
```

The log file will be created in the specified location.
Close any active Appium Inspector session before starting the automation execution.

## 9. Run the Tests
Open a terminal in the project folder.

### 9.1 Execute All Scenarios
```bash
mvn clean test
```
This executes all five scenarios using the configuration file values.

### 9.2 Execute on a Specific Device

```bash
mvn clean test "-Ddevice.udid=DEVICE_ID"
```
Replace DEVICE_ID with the actual device UDID.

### 9.3 Execute Using Command-Line Configuration
```bash
mvn clean test "-Dplatform.name=Android" "-Dexecution.target=local" "-Dparallel.enabled=true" "-Dthread.count=2" "-Ddevice.udids=DEVICE_ID_1,DEVICE_ID_2"
```
This command executes scenarios in parallel across two configured Android devices.
The configuration file does not need to be modified for each execution.

## 10. Run Tests Using Cucumber Tags
Cucumber tags are used to execute selected scenarios. Replace DEVICE_ID with the connected device UDID.

Run only smoke tests:
```bash
mvn clean test "-Ddevice.udid=DEVICE_ID" "-Dcucumber.filter.tags=@smoke"
```

Run only Login tests:
```bash
mvn clean test "-Ddevice.udid=DEVICE_ID" "-Dcucumber.filter.tags=@login"
```

Run Home tests:
```bash
mvn clean test "-Ddevice.udid=DEVICE_ID" "-Dcucumber.filter.tags=@home"
```

Run combined tag expressions:
```bash
mvn clean test "-Ddevice.udid=DEVICE_ID" "-Dcucumber.filter.tags=@smoke and @login"
mvn clean test "-Ddevice.udid=DEVICE_ID" "-Dcucumber.filter.tags=@smoke and @home"
mvn clean test "-Ddevice.udid=DEVICE_ID" "-Dcucumber.filter.tags=@regression and not @smoke"
```

| Tag expression | Expected scenarios |
|---|---:|
| `@smoke` | 2 |
| `@regression` | 5 |
| `@login` | 3 |
| `@home` | 2 |
| `@negative` | 1 |
| `@ui` | 1 |
| `@smoke and @login` | 1 |
| `@smoke and @home` | 1 |
| `@regression and not @smoke` | 3 |

Use `-Dretry.count=0` to verify first-attempt results without retries.

## 11. Parallel Execution
The framework supports parallel scenario execution on multiple local Android devices. Local iOS device allocation is also implemented but has not been runtime tested. Each Maven execution selects one platform.
Parallel execution is managed using TestNG, ThreadLocal and DeviceManager.
Each execution thread gets its own Appium driver instance.
DeviceManager assigns an available device and a separate UiAutomator2 system port to each scenario.
After successful driver cleanup, the device is returned to the available pool. For iOS, the implementation assigns separate WDA and MJPEG ports and a device-specific derived data path.

### 11.1 Parallel Execution Setup

1. Connect two or more Android devices or emulators.
2. Verify that all required devices are online using adb devices.
3. Start the Appium server.
4. Provide the device UDIDs and thread count.

Example:
```bash
mvn clean test "-Dplatform.name=Android" "-Dexecution.target=local" "-Dparallel.enabled=true" "-Dthread.count=2" "-Ddevice.udids=DEVICE_ID_1,DEVICE_ID_2"
```
Replace the device IDs with the actual connected device UDIDs.
Parallel execution was tested using one real Android device and one Android emulator.
The devices were assigned separate system ports, starting from 8200.

### 11.2 Parallel Execution Rules
- Thread count must be at least one.
- Parallel execution must be enabled when using more than one thread.
- Device UDIDs must be provided for parallel execution.
- Duplicate or empty device UDIDs are not allowed.
- Thread count must not exceed the number of configured devices.
- Each active scenario uses a separate device and platform-specific ports.
- Configured port ranges must be valid; iOS WDA and MJPEG ranges must not overlap.
- Ensure the assigned ports are free on the Appium host.
- Cloud parallel execution is not supported by the current Jenkins pipeline.
  The current implementation distributes scenarios across the available devices.
  Parallel device allocation has been implemented and tested for local Android execution.

## 12. Automated Test Scenarios
The framework contains the following five scenarios:

1. Verify successful login with valid credentials.
2. Verify validation messages when submitting empty login fields.
3. Verify UI elements displayed on the Login screen.
4. Verify content displayed under All, Hotels and Holidays tabs.
5. Verify the Home screen after suspending and resuming the application.

These scenarios were selected to cover the main functionality of the application.
Successful login covers the main application flow.
Empty login validation checks whether the correct error messages are displayed.
Login screen validation checks whether the required UI elements are available.
Home screen validation checks tab navigation, selected tab state and content availability.
The background and resume scenario checks whether the application returns to the Home screen after being moved to the background.
The Home feature contains two scenarios and a Background that launches the app, loads valid login data and logs in before each Home scenario. Background is setup, not an additional scenario. The Login feature contains three scenarios, giving exactly five scenarios in total. Successful login also verifies the selected All tab and visible content cards. The successful login and Home tabs scenarios are tagged @smoke; all five are tagged @regression.

## 13. Framework Structure

The project is divided into the following main components:
- **AppiumDriverManager:** Initializes and closes the Appium driver based on the selected platform and execution target.
- **AppiumCapability:** Maintains common Android and iOS capability settings.
- **DeviceManager:** Manages local device allocation and platform-specific ports during parallel execution.
- **Pages:** Contains element locators and page actions for the Login and Home screens.
- **BasePage:** Contains common actions such as clicking, entering text, retrieving text and waiting for elements.
- **Step Definitions:** Connects Cucumber steps with the respective page methods.
- **Hooks:** Handles driver setup, cleanup, scenario logging and screenshot capture.
- **Features:** Contains test scenarios written in Gherkin.
- **TestDataReader:** Reads JSON test data based on the requested criteria.
- **ScenarioContext:** Stores test data required during the current scenario.
- **ConfigReader:** Reads configuration properties and command-line overrides.
- **RetryAnalyzer:** Handles retry attempts for failed scenarios.
- **TestRunner:** Executes Cucumber scenarios using TestNG.
- **Jenkinsfile:** Contains the CI pipeline configuration.

The driver is managed using ThreadLocal to maintain separate driver instances for different execution threads.
Each scenario gets its own driver session. Cleanup is attempted after scenario execution, including when a scenario fails.

Reusable components include driver management, configuration, device allocation, BasePage, test data loading, hooks, retry handling and reporting. Page objects, locators, business-specific steps, feature files and test data must be adapted for each application. The current Login and Home pages use Android locators.

## 14. Element Identification and Waits

Appium Inspector was used to inspect the application elements and identify suitable locators.
Resource IDs and accessibility IDs are used wherever available.
XPath is used where a suitable direct locator is not available.
The date input field is identified within the date picker dialog instead of using an element instance number.
The Home screen content cards are identified using a resource ID pattern because the card IDs contain different index values.
The framework uses explicit waits for element visibility, clickability, focus and selection.
Fixed sleep statements are avoided for element synchronization. The date picker text-mode button uses a targeted single retry when a stale element reference occurs. This is a defensive measure, not proof that the original intermittent failure has been eliminated. BasePage uses Android mobile: type after waiting for focus, and sendKeys for iOS. Background execution uses InteractsWithApps rather than an Android-only driver cast. The iOS paths remain unverified.
The application background duration used in the background and resume scenario is part of the functionality being tested.
Appium Inspector screenshots are available under:

```text
execution-evidence/appium-inspector/
```
These screenshots show the application elements, element hierarchy and locator details.

## 15. Test Data
Test inputs and expected results are maintained separately from automation code in:
```text
src/test/resources/testdata/login.json
```

Example feature step:
```gherkin
And user loads "login" test data
  | valid username |
  | valid password |
  | valid date     |
```

TestDataSteps passes the source name and criteria to TestDataReader. The reader loads the corresponding JSON file and compares the requested criteria directly with each record's criteria array. Matching is exact, case-insensitive and independent of order, after trimming whitespace.

The reader rejects invalid source names, missing files, invalid JSON structure, empty or duplicate criteria and non-textual JSON criteria. Exactly one matching record is required. Zero or multiple matches cause execution to fail with an appropriate error.

The selected record is copied and stored in ScenarioContext, which is shared by step definitions within the same scenario through Cucumber dependency injection. Empty string input values are supported for negative testing.

There is no separate criteria registry. To introduce new criteria, update the relevant feature step and test data record. New business actions or assertions may still require code changes. Criteria are not independently checked against a predefined vocabulary.

## 16. Assertions
Assertions are used to verify the expected application behaviour.
The framework validates:
- Required Login screen elements.
- Successful navigation to the Home screen, selected All tab and visible content cards.
- Validation messages for empty login fields.
- Expected screen based on the test data.
- Selected state of the Home screen tabs.
- Availability of content under each tab.
- Home screen availability after suspending and resuming the application.
  The expected login screen and validation messages are maintained in the JSON test data.
  Validation messages are checked against the expected text instead of checking only whether the error elements are displayed.

## 17. Retry Mechanism
The framework uses TestNG RetryAnalyzer to retry failed scenarios.
The retry count is maintained in the configuration file:

```properties
retry.count=1
```
This means a failed scenario can be retried once after the initial failure.
The retry count can also be overridden from the terminal:

```bash
mvn clean test "-Dretry.count=1"
```

To disable retries:
```bash
mvn clean test "-Dretry.count=0"
```

Each retry starts a new scenario attempt with a new driver session.
Retry details are recorded in the execution logs.
The retry mechanism identifies the Cucumber scenario by finding the PickleWrapper in the TestNG parameters rather than assuming a fixed parameter index. It was tested separately by intentionally failing a scenario and checking whether another attempt was made. Intentional failure results are diagnostic evidence, not acceptance results. For clean acceptance runs, use retry.count=0 and verify five tests with zero failures, errors and skips.
The temporary changes used for failure testing are not part of the final automation scripts.

## 18. Logging
Log4j2 is used for framework logging.
Logs are displayed in the terminal and saved to the following file:

```text
target/logs/automation.log
```
The logs contain information such as:

- Scenario start and completion.
- Scenario name and execution status.
- Driver initialization.
- Device allocation and release.
- Execution thread.
- Page actions.
- Test data selection.
- Retry attempts.
- Screenshot capture.
- Driver cleanup.
- Errors and exceptions.

The Cucumber report also contains device and session information, including the platform, device UDID, platform version, system port, session ID and execution thread.
The framework avoids explicitly logging login credentials.
Appium server logs are collected separately because they contain driver-level communication and session information.
Execution logs should be reviewed for sensitive information before sharing them.

## 19. Screenshot Capture

Screenshots are captured after scenario execution and before closing the Appium driver.
Screenshot capture is controlled using the following configuration properties:
```properties
screenshot.on.failure=true
screenshot.on.success=true
```

Screenshots are attached to the respective scenarios in the Cucumber report.
The same screenshots are also saved as individual PNG files.
Successful scenario screenshots:
```text
target/screenshots/success/
```

Failed scenario screenshots:
```text
target/screenshots/failure/
```

Unique filenames are generated to avoid overwriting screenshots during parallel execution or retries.
The screenshots show the final application state of each scenario attempt.

## 20. Test Reports

After executing the tests, the Cucumber HTML report is generated at:
```text
target/cucumber-reports/cucumber.html
```

The Cucumber JSON report is available at:
```text
target/cucumber-reports/cucumber.json
```

Maven and TestNG execution results are available at:
```text
target/surefire-reports/
```

Framework logs are available at:
```text
target/logs/automation.log
```

Individual screenshots are available at:
```text
target/screenshots/
```

The HTML report can be opened in a web browser.
Screenshots are attached to the respective scenarios based on the screenshot configuration.
Execution reports are generated locally.
The target directory contains generated execution files. Running mvn clean removes the previous target directory.
Required execution evidence should be copied before starting another clean execution.

## 21. Jenkins CI Pipeline
The project contains a Jenkinsfile for executing the automation scripts through Jenkins.
The pipeline supports parameter-based execution, environment checks, sequential execution, local parallel device allocation and report archiving. Android sequential and parallel execution have been tested. iOS and cloud paths have not been validated. The current pipeline selects one platform per build; simultaneous Android and iOS stages are a proposed extension described in DECISIONS.md.

### 21.1 Jenkins Setup
Install Jenkins and make sure the following plugins are available:

- Pipeline
- Git
- JUnit
- HTML Publisher

Make sure Java, Maven, Git, Appium and Android SDK are available on the Jenkins execution machine.
For local Android execution, the required devices and Appium server should be available on the same machine used for execution.

### 21.2 Create a Jenkins Pipeline

1. Open Jenkins.
2. Select New Item.
3. Enter a job name.
4. Select Pipeline.
5. Open the Pipeline configuration.
6. Select Pipeline script from SCM.
7. Select Git as the SCM.
8. Enter the repository URL.
9. Select the branch containing the updated Jenkinsfile.
10. Set the script path to Jenkinsfile.
11. Save the configuration.

Repository URL:
```text
https://github.com/joepreethesh/tui-mobile-automation-assessment.git
```

Run the pipeline once to load the build parameters if required.

### 21.3 Jenkins Build Parameters

| Parameter | Description                                         |
|---|-----------------------------------------------------|
| PLATFORM | Android or iOS                                      |
| EXECUTION_TARGET | Local or cloud                                      |
| TEST_TAGS | Cucumber tag expression                             |
| PARALLEL_ENABLED | Enables parallel execution                          |
| THREAD_COUNT | Number of execution threads                         |
| DEVICE_UDID | Device UDID for sequential Android or iOS execution |
| DEVICE_UDIDS | Device UDIDs for parallel execution                 |
| RETRY_COUNT | Number of retry attempts                            |

### 21.4 Sequential Execution

Example parameter values:

```text
PLATFORM = Android
EXECUTION_TARGET = local
TEST_TAGS =
PARALLEL_ENABLED = false
THREAD_COUNT = 1
DEVICE_UDID = DEVICE_ID
DEVICE_UDIDS =
RETRY_COUNT = 0
```

Leave TEST_TAGS empty to execute all scenarios. The examples use RETRY_COUNT = 0 for first-attempt acceptance testing; set it to 1 to allow one retry.

### 21.5 Parallel Execution

Example parameter values:

```text
PLATFORM = Android
EXECUTION_TARGET = local
TEST_TAGS =
PARALLEL_ENABLED = true
THREAD_COUNT = 2
DEVICE_UDID =
DEVICE_UDIDS = DEVICE_ID_1,DEVICE_ID_2
RETRY_COUNT = 0
```

Replace the device IDs with the actual connected device UDIDs.
Start the Appium server before triggering a local Android build.

### 21.6 Pipeline Stages

The Jenkins pipeline contains the following stages:
1. Checkout
2. Parameter Validation
3. Environment Validation
4. Build
5. Test Execution

The Checkout stage retrieves the source code from Git.
The Parameter Validation stage checks the supplied execution parameters.
The Environment Validation stage checks the local device information and Appium server connection.
The Build stage compiles the project.
The Test Execution stage runs the scenarios using the selected parameters.

### 21.7 Jenkins Reports and Artifacts
The pipeline is configured to archive:
- Cucumber HTML report.
- Cucumber JSON report.
- Framework logs.
- Maven and TestNG reports.
- Success and failure screenshots.

TestNG results are published using the Jenkins JUnit plugin.
The Cucumber HTML report is published using the HTML Publisher plugin.
During local Jenkins testing, the published Cucumber report did not render correctly inside the Jenkins page. The generated report was still available for download.
The downloaded HTML report can be opened separately in a browser.
The Jenkins pipeline has been tested using sequential and parallel local Android execution.

## 22. Execution Evidence

The execution-evidence folder contains evidence collected during framework development and testing.
The evidence includes:

| Folder | Description |
|---|---|
| apk-and-device-inspection | AAPT and ADB inspection outputs |
| appium-inspector | Element inspection and locator screenshots |
| successful-execution | Successful execution reports, logs and screenshots |
| failure-handling | Intentional failure execution reports, logs and screenshots |
| parallel-execution | Parallel Android execution evidence |
| jenkins-sequential | Jenkins sequential execution evidence |
| jenkins-parallel | Jenkins parallel execution evidence |

The successful execution evidence is intended to show normal execution of the automated scenarios. Historical evidence may reflect earlier revisions. Final acceptance evidence should be collected from the updated revision with retries disabled and five tests passing without failures, errors or skips.
The failure-handling evidence was collected by temporarily changing a locator to intentionally fail the empty login validation scenario.
This was done to verify failure handling, retry execution, screenshot capture, logging and driver cleanup. This diagnostic run is not evidence that the acceptance suite passed.
The original locator is used in the final automation scripts.
The parallel execution evidence shows scenario execution using multiple Android devices with separate driver sessions and system ports.
The Jenkins evidence contains build results, execution reports, logs and screenshots collected during CI execution.

## 23. iOS and Cloud Execution
The framework contains separate driver initialization methods for Android and iOS.
The execution target can be selected using:

```properties
execution.target=local
```

or:
```properties
execution.target=cloud
```

### 23.1 iOS Execution

The following configuration properties are available for iOS:

```properties
ios.device.name=
ios.platform.version=
ios.automation.name=XCUITest
ios.app.path=
ios.bundle.id=
ios.wda.local.port=8100
ios.mjpeg.server.port=9100
ios.derived.data.path=target/wda
```

Local iOS execution requires:

- macOS
- Xcode
- Appium XCUITest driver
- Compatible iOS simulator or real device
- iOS application file or installed application bundle ID
- iOS element locators

Install an XCUITest driver version compatible with the installed Appium and Xcode versions. Replace the placeholder below with that version:

```bash
appium driver install xcuitest@<compatible-version>
```

The framework contains iOS driver initialization, capability configuration and local parallel device allocation. Parallel iOS sessions use separate WDA local ports, MJPEG ports and derived data paths. These paths have been implemented but not runtime tested.
However, the supplied application is an Android APK, and the current page objects contain Android locators.
iOS execution has not been tested because an iOS application and macOS execution environment were not available.

### 23.2 Cloud Execution

The following configuration properties are available for cloud execution:
```properties
cloud.url=
cloud.app.id=
```
Cloud execution requires a valid cloud Appium server URL, uploaded application identifier and any additional capabilities required by the cloud provider.
The framework contains driver initialization for cloud execution.
Cloud execution has not been tested because cloud testing access and provider configuration were unavailable. A compatible iOS build is also required for iOS cloud execution.
Provider-specific capabilities and secure credential handling need to be configured before using a cloud device provider.

## 24. Current Scope and Limitations

The current implementation has been tested for:
- Local Android execution on a real device.
- Local Android execution using an emulator.
- Sequential execution.
- Parallel Android execution.
- Criteria-based JSON test data selection.
- Retry handling.
- Success and failure screenshot capture.
- Framework logging and report generation.
- Jenkins sequential and parallel Android execution.

The framework contains common driver initialization and configuration for Android, iOS and cloud execution.
However, the current test scenarios and page locators are specific to the supplied TUI Challenge Android application.
iOS and cloud execution have not been verified.
Simultaneous Android and iOS execution is not currently implemented. The proposed CI approach uses separate platform-specific Jenkins stages, agents, workspaces and Maven executions. Local iOS parallel allocation is implemented but unverified.
To support additional applications, the application-specific page objects, locators, test data and capabilities need to be added or updated.
Further improvements and design decisions are documented in DECISIONS.md.
