# Selenium TestNG Framework

![Selenium TestNG Framework](assets/framework-thumbnail.png)

A Java 21 automation framework built with Selenium, TestNG, and Maven. The project focuses on reusable browser infrastructure, thread-isolated drivers, Page Object foundations, configuration, logging, JSON data access, and Allure reporting. Small verification tests demonstrate the infrastructure rather than a complete business test suite.

## Features

- Chrome and Edge execution, headed or headless.
- Local browser execution and remote execution through Selenium Grid.
- Selenium Manager for local driver discovery and downloads when needed.
- Driver Factory for browser creation and a ThreadLocal-based DriverManager for per-thread access and cleanup.
- TestNG setup and teardown for a fresh browser per test method.
- BasePage helpers for explicit waits, clicks, text entry, and reading text.
- Configuration values overridable through Java system properties.
- SLF4J and Logback logging to the console and a file.
- Allure results, standalone HTML reports, and screenshots on test failure.
- Generic Gson JSON reading without a model class per data structure.
- TestNG suite, package, group, and parallel execution support.

## Technology stack

Versions currently pinned in `pom.xml`:

| Component | Version |
| --- | --- |
| Java | 21 |
| Selenium Java | 4.54.0 |
| TestNG | 7.12.0 |
| SLF4J | 2.0.19 |
| Logback Classic | 1.6.8 |
| Gson | 2.15.0 |
| Allure TestNG adapter | 3.0.0 |
| Allure Maven plugin | 3.2.0 |
| Maven Surefire plugin | 3.5.4 |

## Prerequisites

- JDK 21 and Maven available in your terminal.
- Chrome or Edge installed for direct local execution.
- Network access to download Maven dependencies and, when needed, browser drivers.
- A running Grid endpoint for remote execution.
- Docker Desktop or Docker Engine only if you choose container-based Grid.

Check your tools:

```powershell
java -version
mvn --version
```

## Getting started

```powershell
git clone https://github.com/siddharthaprincipalqa/Selenium-TestNG-Framework.git
cd Selenium-TestNG-Framework
mvn clean test
```

Alternatively, open `pom.xml` as a Maven project in IntelliJ IDEA, select JDK 21, reload Maven, and run `testng.xml`.

The default configuration opens visible Chrome browsers. `mvn clean` removes the entire `target` folder, including previous results, reports, and logs.

## Project structure

```text
Selenium-TestNG-Framework/
|-- assets/
|   `-- framework-thumbnail.png
|-- pom.xml
|-- testng.xml
`-- src/test/
    |-- java/com/framework/
    |   |-- base/BaseTest.java
    |   |-- config/ConfigReader.java
    |   |-- data/JsonDataReader.java
    |   |-- driver/DriverFactory.java
    |   |-- driver/DriverManager.java
    |   |-- listeners/TestListener.java
    |   |-- pages/BasePage.java
    |   |-- tests/DriverVerificationTest.java
    |   |-- tests/JsonReaderVerificationTest.java
    |   `-- utils/ScreenshotUtils.java
    `-- resources/
        |-- config.properties
        |-- logback-test.xml
        |-- allure.properties
        `-- testdata/sample-data.json
```

## Execution flow

```mermaid
flowchart TD
    Maven[Maven Surefire] --> Suite[TestNG suite and group selection]
    Suite --> Setup[BaseTest BeforeMethod]
    Config[ConfigReader] --> Factory[DriverFactory]
    Setup --> Factory
    Factory --> Local[Local Chrome or Edge]
    Factory --> Grid[RemoteWebDriver to Selenium Grid]
    Local --> Manager[DriverManager: one driver per thread]
    Grid --> Manager
    Manager --> Test[Test method and Page Objects]
    Test --> Failure[On failure: listener attaches screenshot to Allure]
    Test --> Cleanup[BaseTest AfterMethod]
    Failure --> Cleanup
    Cleanup --> Quit[Quit browser and remove ThreadLocal value]
```

Browser-free checks, such as JSON reading, do not extend `BaseTest` and do not create a browser.

## Configuration

Default values in `src/test/resources/config.properties`:

```properties
browser=chrome
base.url=https://www.saucedemo.com/
headless=false
timeout.seconds=10
execution.mode=local
grid.url=http://localhost:4444
```

| Property | Purpose |
| --- | --- |
| `browser` | `chrome` or `edge` |
| `base.url` | URL used by verification tests; browser creation itself does not navigate |
| `headless` | `true` runs without a visible browser window |
| `timeout.seconds` | Explicit-wait timeout used by BasePage |
| `execution.mode` | `local` creates a driver directly; `grid` uses RemoteWebDriver |
| `grid.url` | Grid server endpoint, read only for Grid execution |

System properties take priority over the file, allowing a run-specific override:

```powershell
mvn clean test "-Dbrowser=edge"
mvn clean test "-Dbrowser=chrome" "-Dheadless=true"
```

## Selecting tests

### Use the configured suite

```powershell
mvn clean test
```

Surefire loads `testng.xml`. The current suite selects package `com.framework.tests`, includes `smoke`, excludes `regression` and `disabled`, and allows up to three concurrent test methods.

Exclusions take priority: a method tagged with both `smoke` and `regression` is excluded. Currently the two browser checks are smoke-only, while the JSON check has both tags and is therefore excluded from the default suite.

To select different groups through the suite, edit its `<groups>` section. Avoid selecting the same tests in overlapping `<test>` sections unless repeat execution is intended.

### Select classes or packages directly

```powershell
mvn clean test "-Dtest=DriverVerificationTest"
mvn clean test "-Dtest=JsonReaderVerificationTest"
mvn clean test "-Dtest=com/framework/tests/*Test"
```

`-Dtest` bypasses the suite XML. The package example selects classes ending in `Test` directly in that package.

### Select groups directly

```powershell
mvn clean test "-Dtest=*Test" "-Dgroups=smoke"
mvn clean test "-Dtest=*Test" "-Dgroups=smoke,regression"
```

Because these commands bypass the XML, supply parallel settings explicitly when required:

```powershell
mvn clean test "-Dtest=*Test" "-Dgroups=smoke" "-Dparallel=methods" "-DthreadCount=2"
```

## Parallel execution

The suite currently uses:

```xml
<suite name="Framework Verification Suite"
       parallel="methods"
       thread-count="3">
```

`DriverManager` stores a separate WebDriver reference for each thread. `BaseTest` creates and registers a browser before each test method, then quits it and removes the thread-local reference afterward. Keep page instances and mutable test data isolated too; ThreadLocal does not make arbitrary shared objects thread-safe.

Remote browser concurrency is also limited by Grid capacity. If TestNG submits more sessions than Grid can run, excess requests queue.

## Selenium Grid Standalone

Download the matching Selenium Server JAR from [Selenium downloads](https://www.selenium.dev/downloads/).

From the directory containing the JAR:

```powershell
java -jar selenium-server-4.54.0.jar standalone --selenium-manager true --host 127.0.0.1
```

Keep the server running. Open [Grid on port 4444](http://127.0.0.1:4444), then run tests from the project terminal:

```powershell
mvn clean test "-Dexecution.mode=grid" "-Dgrid.url=http://127.0.0.1:4444" "-Dbrowser=chrome"
```

The Grid server creates the browsers on its own machine. Test source files do not need to be copied to the browser nodes.

## Selenium Grid in Docker

With Docker running, pull the pinned image:

```powershell
docker pull selenium/standalone-chrome:4.54.0-20261124
```

Create a Chrome Grid container with up to two browser sessions:

```powershell
docker run -d --name selenium-chrome --shm-size=2g -e SE_NODE_MAX_SESSIONS=2 -p 127.0.0.1:4445:4444 -p 127.0.0.1:7900:7900 selenium/standalone-chrome:4.54.0-20261124
```

Use an unused container name, or stop and remove the previous practice container before recreating it with different settings:

```powershell
docker stop selenium-chrome
docker rm selenium-chrome
```

Dashboard: [Grid on port 4445](http://127.0.0.1:4445). Port 4445 avoids conflicting with a JAR-based Grid on port 4444.

Run tests:

```powershell
mvn clean test "-Dexecution.mode=grid" "-Dgrid.url=http://127.0.0.1:4445" "-Dbrowser=chrome" "-Dheadless=false"
```

Chrome runs inside the Linux container, so it does not appear as a Windows browser window. The browser sessions end during teardown; the Grid container remains running until stopped. Docker is optional for local or JAR-based Grid execution.

## Allure reporting

Raw results are written to `target/allure-results`.

Generate a saved HTML report:

```powershell
mvn allure:report
```

The plugin is configured with `<singleFile>true</singleFile>`. Open:

```text
target/site/allure-maven-plugin/index.html
```

Copy the HTML outside `target` to preserve or share it before the next clean build. Verify attachments open from the copied file.

For a local report server:

```powershell
mvn allure:serve
```

Keep the command running while using the printed localhost URL; press Ctrl+C to stop it. Report commands display existing results and do not execute tests.

The first report generation provisions reporting tools and needs network access. If your organization requires an internal npm registry, provide its approved URL:

```powershell
mvn allure:report "-Dallure.npm.registry=https://YOUR_APPROVED_REGISTRY/"
```

Replace the placeholder with your environment's approved registry URL. Do not commit authentication credentials.

### Failure screenshots

`TestListener`, registered through `BaseTest`, captures screenshots on test-method failures and attaches them to Allure. Passing tests do not receive screenshots. A browser that never navigated will produce a blank-page screenshot. Browser setup failures and browser-free tests may have no browser available to capture.

Old JSON files can make separate manual executions appear as retries in Allure. Use `mvn clean test` for fresh results.

## Logging

`logback-test.xml` writes to:

- The console.
- `target/logs/framework.log`.

Framework loggers under `com.framework` use DEBUG; other loggers inherit the root INFO level. Log entries include timestamps, thread names, levels, and logger names. The log file is not automatically attached to Allure.

## JSON data access

Use `JsonDataReader` with classpath-relative resource names:

```java
JsonArray records = JsonDataReader.readArray("testdata/sample-data.json");
JsonObject first = records.get(0).getAsJsonObject();
String name = first.get("name").getAsString();
int quantity = first.get("quantity").getAsInt();

JsonObject address = first.getAsJsonObject("address");
String city = address.get("City").getAsString();
```

- `readObject(path)` expects an object root (`{}`).
- `readArray(path)` expects an array root (`[]`).
- `read(path)` returns a general JsonElement.
- Keys are case-sensitive; check optional fields before accessing them.
- No structure-specific Java model is required.

Reading JSON does not rerun a test for every record. TestNG DataProviders are a separate integration and are not currently implemented in this project.

## Extending the framework

- Browser-based verification classes extend `BaseTest`.
- Concrete Page Objects extend `BasePage` and receive the current test's driver.
- Keep UI locators and actions in Page Objects; keep assertions in tests.
- Use `ConfigReader.get(key)` for execution settings.
- Keep generic data readers independent of browser lifecycle.
- Register reusable execution behavior through TestNG listeners.

## Current scope and remaining work

Implemented and exercised: local Chrome/Edge, headless execution, parallel local execution, JAR-based Grid, Docker-based Grid, logging, JSON access, and Allure failure attachments.

Still pending: confirmation of two simultaneous browser sessions in the two-slot Docker container, a CI workflow for this repository, reusable JSON DataProvider integration, and optional CSV/Excel handlers. No retry analyzer or Cucumber integration is included in this framework.

## References

- [Selenium documentation](https://www.selenium.dev/documentation/)
- [TestNG documentation](https://testng.org/)
- [Maven Surefire](https://maven.apache.org/surefire/maven-surefire-plugin/)
- [Allure TestNG](https://allurereport.org/docs/testng/)
- [Docker Selenium images](https://github.com/SeleniumHQ/docker-selenium)