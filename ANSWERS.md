# Selenium Automation Testing – Scenario-Based Assessment Answers

Each question is worth 10 marks. The answers below are written in an assessment-ready format, followed by practical implementation guidance.

---

## Q1. Dynamic Web Element Identification and Locator Strategy

### 1. Why does the existing script fail?
The script uses a hard-coded ID such as `login_btn_123`. The application generates a different suffix after refresh, so the old locator no longer matches the button. Selenium may throw `NoSuchElementException`.

### 2. Dynamic XPath and CSS
If the button ID always contains the stable text `login_btn`:

```java
By loginButton = By.xpath("//button[contains(@id,'login_btn')]");
```

If the ID always starts with that text:

```java
By loginButton = By.cssSelector("button[id^='login_btn']");
```

`contains()` matches an attribute containing a substring. `starts-with()` in XPath and `^=` in CSS match a prefix. Confirm the selector is unique; otherwise refine it using button text, form/container, or another stable attribute.

### 3. Absolute XPath vs Relative XPath
- Absolute XPath starts at the document root and follows the complete DOM hierarchy, e.g. `/html/body/div/form/button`.
- Relative XPath starts from a matching node anywhere in the document, e.g. `//button[@type='submit']`.
- Absolute XPath is usually brittle because inserting or moving a parent node can break it. Relative XPath is generally easier to maintain.

### 4. Stable locator strategy
Prefer, in order of practical suitability: unique stable `id` or `name`; dedicated attributes such as `data-testid`; accessible labels/roles where supported; CSS selectors; and well-scoped relative XPath. Avoid positional XPath and long absolute paths. Ask developers to provide stable test attributes when possible.

### 5. Java code

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
WebElement login = wait.until(
    ExpectedConditions.elementToBeClickable(
        By.xpath("//button[contains(@id,'login_btn')]")
    )
);
login.click();
```

**Validation:** assert that the expected page or login result appears after clicking.

---

## Q2. Synchronization Issues and Wait Mechanisms

### 6. Root cause
The account details are loaded asynchronously after the login request. The script searches immediately, before the element exists or becomes visible. This is a synchronization/timing issue, not necessarily a missing element.

### 7. Wait comparison
- **Implicit Wait:** global timeout applied when locating elements. It polls internally until the element is found or timeout expires.
- **Explicit Wait:** waits for a particular condition on a particular element, such as visibility or clickability.
- **Fluent Wait:** a configurable explicit wait with polling interval and selected ignored exceptions.

### 8. Best choice
Use **Explicit Wait** because the test needs a specific condition: the account balance becomes visible after server processing. It is targeted and readable. Use Fluent Wait if a custom polling interval or exception handling is genuinely required.

### 9. Java code

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
WebElement balance = wait.until(
    ExpectedConditions.visibilityOfElementLocated(
        By.id("accountBalance")
    )
);
String actualBalance = balance.getText();
Assert.assertFalse(actualBalance.isBlank(), "Balance should be displayed");
```

Fluent Wait example:

```java
Wait<WebDriver> fluentWait = new FluentWait<>(driver)
    .withTimeout(Duration.ofSeconds(15))
    .pollingEvery(Duration.ofMillis(500))
    .ignoring(NoSuchElementException.class);

WebElement balance = fluentWait.until(
    d -> d.findElement(By.id("accountBalance"))
);
```

Do not combine large implicit and explicit waits because the resulting total wait can become unpredictable.

### 10. AI intelligent waits
An AI-assisted system can learn from historical page-load and element-ready timings, identify likely asynchronous dependencies, and recommend condition-based waits. It can use DOM changes, network/performance telemetry, and previous execution data to suggest better wait conditions. It should still use deterministic Selenium conditions and bounded timeouts; AI must not hide genuine application defects.

---

## Q3. Multiple Windows, Frames and JavaScript Alerts

### 11. Parent to child window
Store the parent handle, click the link/button, wait for a second window, then switch to the handle that is not the parent.

### 12. Switch to iframe
Use `driver.switchTo().frame()` with a frame name/id, index, or located WebElement. Prefer a stable id/name or WebElement over index.

### 13. Retrieve customer information
After switching into the frame, locate the customer element and call `getText()`. Return to the main document with `defaultContent()` when finished.

### 14. Confirmation alert
Switch using `driver.switchTo().alert()`. Read its text if required, then call `accept()` to confirm or `dismiss()` to cancel.

### 15. Java code

```java
String parent = driver.getWindowHandle();
driver.findElement(By.id("policyDetails")).click();

new WebDriverWait(driver, Duration.ofSeconds(10))
    .until(ExpectedConditions.numberOfWindowsToBe(2));

for (String handle : driver.getWindowHandles()) {
    if (!handle.equals(parent)) {
        driver.switchTo().window(handle);
        break;
    }
}

WebElement frame = driver.findElement(By.cssSelector("iframe#customerFrame"));
driver.switchTo().frame(frame);

String customerName = driver.findElement(By.id("customerName")).getText();
System.out.println("Customer: " + customerName);

driver.switchTo().defaultContent();
driver.findElement(By.id("deletePolicy")).click();

Alert confirmation = new WebDriverWait(driver, Duration.ofSeconds(5))
    .until(ExpectedConditions.alertIsPresent());

System.out.println(confirmation.getText());
confirmation.accept();

driver.switchTo().window(parent);
```

**Validation:** verify a success message or that the policy is no longer present. Use application-specific selectors.

---

## Q4. Complex Web Forms and User Interactions

### 16. Suitable Selenium methods
- Text box: `sendKeys()`, `clear()`, `getAttribute("value")`.
- Radio button: `click()`, `isSelected()`.
- Dropdown: `new Select(element)`, `selectByVisibleText()`, `selectByValue()`.
- Checkbox: `click()`, `isSelected()`, `isEnabled()`.
- File upload: `sendKeys(absoluteFilePath)` on `input[type=file]`.
- Submit: `click()` and then wait for a confirmation condition.

### 17. Select class
`Select` supports HTML `<select>` elements. For single-select dropdowns, choose one option with `selectByVisibleText`, `selectByValue`, or `selectByIndex`. For multi-select dropdowns, use the same methods multiple times and check `isMultiple()`. It does not work with custom JavaScript dropdowns built from `div`/`li`; those must be handled as ordinary WebElements.

### 18. Dynamically enabled checkboxes
Select the department first, wait until the relevant checkbox is enabled, then select it only if it is not already selected.

### 19. File upload
Send the absolute path directly to the file input. Selenium does not automate the operating-system file chooser dialog through ordinary `click()`.

### 20. Java code

```java
driver.findElement(By.id("studentName")).sendKeys("Arun");

WebElement male = driver.findElement(By.id("male"));
if (!male.isSelected()) male.click();

Select department = new Select(driver.findElement(By.id("department")));
department.selectByVisibleText("Computer Science");

WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
WebElement javaSkill = wait.until(
    ExpectedConditions.elementToBeClickable(By.id("javaSkill"))
);
if (!javaSkill.isSelected()) javaSkill.click();

String certificate = Paths.get("test-data", "certificate.pdf")
                          .toAbsolutePath().toString();
driver.findElement(By.cssSelector("input[type='file']"))
      .sendKeys(certificate);

driver.findElement(By.id("submit")).click();

WebElement confirmation = wait.until(
    ExpectedConditions.visibilityOfElementLocated(By.id("successMessage"))
);
Assert.assertTrue(confirmation.isDisplayed());
```

Imports needed: `java.nio.file.Paths`, Selenium `Select`, `WebDriverWait`, `ExpectedConditions`, and TestNG `Assert`. Replace all sample IDs, option text, and file path with actual test-environment values.

---

## Q5. Dynamic Web Tables

### 21. Count rows and columns dynamically
Use `findElements()` with row and cell locators. The returned list size gives the current count.

```java
List<WebElement> rows = driver.findElements(By.cssSelector("#transactions tbody tr"));
int rowCount = rows.size();
int columnCount = rows.isEmpty() ? 0 :
    rows.get(0).findElements(By.tagName("td")).size();
```

### 22. XPath for Customer ID C102

```xpath
//table[@id='transactions']//tr[td[normalize-space()='C102']]
```

### 23–24. Retrieve amount and status / traverse
Locate the row by its customer ID, then read cells by their known column positions. In the supplied table, Amount is column 4 and Status is column 5.

```java
WebElement row = driver.findElement(
    By.xpath("//table[@id='transactions']//tr[td[normalize-space()='C102']]")
);
List<WebElement> cells = row.findElements(By.tagName("td"));
String amount = cells.get(3).getText();
String status = cells.get(4).getText();
```

A more maintainable approach is to map column headers to indexes rather than hard-code indexes, especially when columns can move.

### 25. Validate status

```java
Assert.assertEquals(status.trim(), "Success",
    "Transaction status should be Success");
```

For C102 in the scenario, the expected status is `Pending`, so a test expecting `Success` should fail. This is an important negative/exception validation.

---

## Q6. TestNG and Data-Driven Testing

### 26. @DataProvider
`@DataProvider` returns a two-dimensional `Object[][]` array. TestNG runs the same test method once for each row, passing the username and password as parameters.

### 27. Test method

```java
@DataProvider(name = "loginData")
public Object[][] loginData() {
    return new Object[][] {
        {"validUser", "validPassword", true},
        {"lockedUser", "validPassword", false},
        {"unknownUser", "wrongPassword", false}
    };
}

@Test(dataProvider = "loginData")
public void verifyLogin(String username, String password, boolean expectedSuccess) {
    // Enter username/password, click login, then assert the observed result.
}
```

For 100 combinations, load data from CSV/Excel/database or generate the `Object[][]` from a controlled data source. Never commit real passwords.

### 28. Annotations
- `@BeforeMethod`: runs before each test method; commonly creates a fresh driver and opens the application.
- `@AfterMethod`: runs after each test method; commonly captures cleanup information and quits the driver.
- `@Test`: marks a method as a TestNG test.

### 29. priority, dependsOnMethods, invocationCount
- `priority`: controls ordering (lower number runs earlier); avoid relying on order when tests can be independent.
- `dependsOnMethods`: runs a test only after its dependency succeeds; a failed dependency causes dependent tests to be skipped.
- `invocationCount`: repeats a test method a specified number of times, useful for repeatability checks, not a substitute for different datasets.

### 30. Parallel execution
TestNG supports parallel modes such as `methods`, `classes`, `tests`, and `instances` in `testng.xml`. It reduces elapsed time by running independent tests concurrently. Use isolated WebDriver instances (often `ThreadLocal<WebDriver>`), unique test data, and thread-safe reporting to avoid collisions.

---

## Q7. Page Object Model Framework

### 31. Limitations of one large class
- UI locators and test logic are mixed.
- Duplicate code increases.
- UI changes require edits in many tests.
- Debugging and reuse become difficult.
- Parallel execution and team ownership become harder.

### 32–33. POM design
Create one Page Class per page or meaningful component. Store locators and page actions in the page class. Keep assertions and test scenarios in Test Classes. Tests call page methods instead of repeating locators.

Example:
- `LoginPage`: username, password, login button, `login()` method.
- `ProductPage`: search field, results, add-to-cart action.
- `CartPage`: cart items and checkout action.
- `CheckoutPage`: payment and order confirmation.

### 34. PageFactory and Object Repository
`PageFactory.initElements(driver, this)` initializes fields annotated with `@FindBy`. It is an optional convenience layer, not a requirement for POM. An object repository centralizes locator definitions; in POM, locators are commonly kept inside their relevant page classes.

### 35. Suggested Maven structure

```text
src/main/java
  base/DriverFactory.java
  pages/LoginPage.java
  pages/ProductPage.java
  utilities/ConfigReader.java
  utilities/WaitUtils.java
src/test/java
  tests/LoginPageTest.java
  listeners/FailureScreenshotListener.java
src/test/resources
  testng.xml
  config.properties
```

Use Maven for dependency and build management, TestNG for test lifecycle/data providers, POM for page abstraction, and utilities for common operations.

---

## Q8. Failure Handling, Screenshots, Logging and Listeners

### 36. Automatic screenshots
Use `TakesScreenshot` in a TestNG listener's `onTestFailure()` callback. Create a unique filename and save it under a screenshots directory. Ensure the WebDriver is still available when the listener executes.

### 37. ITestListener vs ISuiteListener
- `ITestListener` receives test-level events: test start, success, failure, skip, and finish.
- `ISuiteListener` receives suite-level events: suite start and suite finish. It is useful for suite-wide setup/summary activities.

### 38. Log4j
Add Log4j2 API and Core dependencies, configure appenders/levels in `log4j2.xml`, and use a logger to record test start, actions, results, and exceptions. Avoid logging passwords, tokens, or personal data.

### 39. Exception handling
Use specific exception handling where recovery is possible, add meaningful error messages, preserve the original exception, and always clean up resources in `finally` or TestNG teardown. Do not catch and ignore exceptions because that can make a failed test look successful.

### 40. Reporting design
For every test failure, record:
- Test method and class
- Failure message and exception/stack trace
- Screenshot file path
- Timestamp
- Browser and environment
- Build/run identifier

Use TestNG reports plus a listener and logging framework. For larger suites, publish artifacts to CI (for example, an HTML report and screenshots directory).

---

## Q9. Cross-Browser Testing and Parallel Execution

### 41. Driver configuration
Selenium 4.6+ includes Selenium Manager, which can usually discover/download compatible drivers automatically. Instantiate `ChromeDriver`, `FirefoxDriver`, or `EdgeDriver`. In controlled CI environments, pin browser versions and manage drivers consistently.

### 42. TestNG XML parameterization

```xml
<suite name="CrossBrowserSuite" parallel="tests" thread-count="3">
  <test name="ChromeTests">
    <parameter name="browser" value="chrome"/>
    <classes><class name="tests.LoginPageTest"/></classes>
  </test>
  <test name="FirefoxTests">
    <parameter name="browser" value="firefox"/>
    <classes><class name="tests.LoginPageTest"/></classes>
  </test>
  <test name="EdgeTests">
    <parameter name="browser" value="edge"/>
    <classes><class name="tests.LoginPageTest"/></classes>
  </test>
</suite>
```

The test setup reads `@Parameters("browser")` and creates the requested driver.

### 43. Parallel execution
Set `parallel="tests"` and an appropriate `thread-count` in TestNG XML. Ensure each parallel test gets its own WebDriver, test data, and output file.

### 44. Browser-specific failure causes
- Different rendering, timing, or JavaScript behavior
- Browser-specific permissions/popups
- Unsupported CSS/JavaScript features
- Different viewport sizes or zoom
- Driver/browser version mismatch
- Tests depending on execution order or shared state

### 45. Strategy
Run a smoke suite on all supported browsers for each build, then a broader regression suite on a schedule. Parameterize the browser, isolate sessions, label reports by browser, and compare failures across browser/version combinations. Investigate reproducible product compatibility defects separately from test synchronization issues.

---

## Q10. AI-Integrated Selenium Automation

### 46. AI self-healing locators
Store locator candidates and element fingerprints (tag, stable attributes, accessible name, nearby labels, DOM relationships). If the primary locator fails, a controlled recovery component can compare current DOM candidates with the stored fingerprint and rank alternatives. Accept a replacement only above a confidence threshold, log the healing event, and require review for high-risk actions. Never silently click a vaguely similar element.

### 47. AI-assisted test generation
Parse user stories, acceptance criteria, and requirements into scenarios (positive, negative, boundary, role/access). Generate draft test steps and data, map steps to reusable page actions, then have a tester review and approve them. Execute in a test environment and trace each test back to its requirement.

### 48. Intelligent waits
Analyze historical element readiness, DOM mutation patterns, and application performance telemetry to recommend explicit conditions and timeout ranges. Use bounded explicit waits such as visibility, clickability, or a specific state. Avoid arbitrary long sleeps and never let AI waits conceal a slow or broken application.

### 49. AI-assisted failure analysis
Collect screenshot, DOM snapshot (where permitted), browser/OS/version, logs, exception, stack trace, and timestamp. Classify likely causes (locator changed, timing, test data, browser compatibility, application/server error), group similar failures, and suggest likely fixes with evidence. Keep the original failure and require human approval before changing tests.

### 50. AI-driven test optimization
Use requirement risk, code-change impact, historical failure rate, business criticality, and test execution cost to prioritize tests. Run impacted high-risk tests first, retain a full scheduled regression suite, and monitor escaped defects to ensure optimization does not reduce coverage. Track coverage and false-negative risk.

**Conclusion:** AI can assist test generation, locator recovery, failure triage, and prioritization. Selenium remains the browser automation engine, while AI components provide recommendations that must be validated and audited.
