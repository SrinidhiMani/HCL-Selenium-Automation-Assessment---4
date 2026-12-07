# HCL-Style Selenium Automation Assessment – Answers & Maven Project

This folder contains answers for all 10 scenario-based questions (100 marks), Java Selenium examples, TestNG configuration, and a Maven project structure.

## Requirements
- JDK 17+
- Maven 3.8+
- VS Code with Extension Pack for Java (recommended)
- Chrome / Firefox / Microsoft Edge for the relevant browser tests

## Open and run
1. Extract the ZIP file.
2. Open the extracted `HCL_Selenium_Assessment_Answers` folder in VS Code.
3. Open the VS Code terminal in the project root (the folder containing `pom.xml`).
4. Run:

```bash
mvn clean test
```

The included TestNG smoke test is deliberately local and does not need a live website. Browser examples are reusable templates: replace the sample URLs, selectors, test data, and file paths with those from your application before running them.

To run a standalone Java example that has a `main` method, use the Maven exec plugin, for example:

```bash
mvn -Dexec.mainClass="examples.q1.DynamicLocatorDemo" org.codehaus.mojo:exec-maven-plugin:3.5.0:java
```

## Project structure

```text
HCL_Selenium_Assessment_Answers/
├── pom.xml
├── README.md
├── ANSWERS.md
├── .gitignore
├── testng.xml
├── log4j2.xml
└── src/
    ├── main/java/examples/
    │   ├── q1/DynamicLocatorDemo.java
    │   ├── q2/WaitDemo.java
    │   ├── q3/WindowFrameAlertDemo.java
    │   ├── q4/FormAutomationDemo.java
    │   ├── q5/DynamicTableDemo.java
    │   ├── q6/DataProviderLoginTest.java
    │   ├── q7/pages/LoginPage.java
    │   ├── q7/tests/LoginPageTest.java
    │   ├── q8/FailureScreenshotListener.java
    │   └── q9/BrowserFactory.java
    └── test/java/smoke/ProjectSmokeTest.java
```

## Important notes
- Selenium cannot bypass an application’s authentication, CAPTCHA, OTP, or authorization controls. Use approved test accounts and test environments.
- A dynamic locator must be based on a stable attribute or relationship. `contains()` is only suitable when the matching substring is unique enough.
- Do not mix implicit and explicit waits casually; Selenium warns this can cause unpredictable wait durations. This project uses explicit waits in examples.
- TestNG parallel tests need isolated WebDriver instances (for example, `ThreadLocal<WebDriver>`) and independent test data.
- `PageFactory` is optional. Plain `By` locators are often easier to debug and maintain.
- AI self-healing and AI test generation in Q10 are proposed architecture patterns, not functionality magically provided by Selenium itself.
