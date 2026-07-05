# Mobile Automation Framework

> **BrowserStack + Appium + Java + TestNG + Allure**  
> Cross-platform mobile test automation for Android and iOS using the Sauce Demo sample app.

---

## 📋 Table of Contents

- [Technology Stack](#-technology-stack)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Setup & Installation](#-setup--installation)
- [Configuration](#-configuration)
- [Running Tests](#-running-tests)
- [Test Suites](#-test-suites)
- [Allure Reports](#-allure-reports)
- [CI/CD Pipeline](#-cicd-pipeline)
- [Framework Architecture](#-framework-architecture)
- [Contributing](#-contributing)

---

## 🛠 Technology Stack

| Tool/Library         | Version     | Purpose                            |
|----------------------|-------------|------------------------------------|
| Java                 | 25.0.2      | Core programming language          |
| Apache Maven         | 3.9.16      | Build & dependency management      |
| Appium Java Client   | 9.3.0       | Mobile automation client           |
| Selenium             | 4.27.0      | WebDriver API foundation           |
| TestNG               | 7.10.2      | Test runner & parallel execution   |
| Allure               | 2.29.0      | Test reporting                     |
| BrowserStack SDK     | 1.29.2      | Cloud device execution             |
| Log4j2               | 2.24.3      | Logging                            |
| Jackson              | 2.18.2      | JSON data parsing                  |
| Apache POI           | 5.3.0       | Excel test data reading            |
| Lombok               | 1.18.36     | Boilerplate reduction              |

---

## 📁 Project Structure

```
mobile-automation-framework/
├── .github/
│   └── workflows/
│       └── pipeline.yml             # GitHub Actions CI/CD
├── src/
│   ├── main/
│   │   ├── java/com/company/project/
│   │   │   ├── drivers/
│   │   │   │   └── DriverFactory.java       # Thread-safe BrowserStack driver init
│   │   │   ├── helpers/
│   │   │   │   ├── Gestures.java            # W3C gesture utilities
│   │   │   │   └── WaitUtils.java           # Explicit & fluent waits
│   │   │   ├── pages/
│   │   │   │   ├── android/                 # Android-specific screens
│   │   │   │   ├── ios/                     # iOS-specific screens
│   │   │   │   ├── common/                  # Shared pages (Cart, Checkout)
│   │   │   │   ├── BasePage.java
│   │   │   │   ├── HomePage.java
│   │   │   │   └── LoginPage.java
│   │   │   └── utils/
│   │   │       ├── ConfigReader.java         # Properties file reader
│   │   │       └── DataProviderUtil.java     # JSON & Excel data providers
│   │   └── resources/
│   │       ├── browserstack.yml             # BrowserStack SDK config
│   │       ├── config.properties            # Environment & capability config
│   │       └── log4j2.xml                   # Logging configuration
│   └── test/
│       ├── java/com/company/project/
│       │   ├── base/
│       │   │   └── BaseTest.java            # Setup/teardown hooks
│       │   ├── listeners/
│       │   │   └── TestListener.java        # TestNG event listener
│       │   └── tests/
│       │       ├── AuthTests.java           # Authentication test cases
│       │       └── CheckoutTests.java       # Checkout E2E test cases
│       └── resources/
│           ├── testdata/
│           │   ├── loginData.json
│           │   └── userData.xlsx
│           └── suites/
│               ├── regression-suite.xml
│               └── sanity-suite.xml
├── .gitignore
├── pom.xml
└── README.md
```

---

## ✅ Prerequisites

Ensure the following are installed and configured:

| Requirement        | Version    | Check Command              |
|--------------------|------------|----------------------------|
| Java JDK           | 25.0.2+    | `java -version`            |
| Apache Maven       | 3.9.16+    | `mvn -version`             |
| Git                | Latest     | `git --version`            |
| BrowserStack Account | Active   | [browserstack.com](https://www.browserstack.com) |

> **Note:** No local Appium server is needed — tests run on BrowserStack cloud.

---

## ⚙️ Setup & Installation

### 1. Clone the Repository

```bash
git clone https://github.com/your-org/mobile-automation-framework.git
cd mobile-automation-framework
```

### 2. Install Dependencies

```bash
mvn clean install -DskipTests
```

### 3. Configure Credentials

Update `src/main/resources/config.properties`:

```properties
browserstack.username=brajeshsingh_SWeGEy
browserstack.accesskey=9PibKd9Uqwkxtknh9Lgf
```

Or pass via command-line:

```bash
mvn test -DbrowserStack.username=YOUR_USERNAME -DbrowserStack.accesskey=YOUR_KEY
```

---

## 🔧 Configuration

### `config.properties`

| Property               | Default                      | Description                        |
|------------------------|------------------------------|------------------------------------|
| `platform`             | `android`                    | Target platform (`android`/`ios`)  |
| `browserstack.username`| *(required)*                 | BrowserStack username              |
| `browserstack.accesskey`| *(required)*                | BrowserStack access key            |
| `explicit.wait`        | `30`                         | WebDriverWait timeout (seconds)    |
| `fluent.wait`          | `20`                         | FluentWait timeout (seconds)       |
| `video.recording`      | `true`                       | Enable BrowserStack video          |

### BrowserStack Apps

| Platform | App Hash                                        |
|----------|-------------------------------------------------|
| Android  | `bs://ea6e1abdf18bc55b6ceca87bcde87ae02e36b141` |
| iOS      | `bs://4111d1b1938a1bb8fef2a64e1de056110d89fa83` |

---

## ▶️ Running Tests

### Android Regression Suite

```bash
mvn clean test -Pandroid-regression
```

### iOS Regression Suite

```bash
mvn clean test -Pios-regression
```

### Sanity Suite (Android)

```bash
mvn clean test -Psanity -Dplatform=android
```

### Sanity Suite (iOS)

```bash
mvn clean test -Psanity -Dplatform=ios
```

### Run Specific Test Class

```bash
mvn clean test -Dplatform=android -Dtest=AuthTests
```

### Run Specific Test Method

```bash
mvn clean test -Dplatform=android -Dtest=AuthTests#TC_AUTH_001_validLogin_standardUser
```

---

## 📊 Test Suites

| Suite             | File                     | Tests Included                    |
|-------------------|--------------------------|-----------------------------------|
| Regression        | `regression-suite.xml`   | All Auth + Checkout (Android+iOS) |
| Sanity            | `sanity-suite.xml`       | Smoke tests only                  |

### Test Coverage

#### Auth Tests (AuthTests.java)
| ID           | Description                           | Severity |
|--------------|---------------------------------------|----------|
| TC-AUTH-001  | Valid login - standard user           | BLOCKER  |
| TC-AUTH-002  | Invalid login - wrong password        | CRITICAL |
| TC-AUTH-003  | Locked out user error                 | NORMAL   |
| TC-AUTH-004  | Empty username validation             | NORMAL   |
| TC-AUTH-005  | Empty password validation             | NORMAL   |
| TC-AUTH-006  | Performance glitch user login         | NORMAL   |
| TC-AUTH-007  | Logout redirects to login page        | CRITICAL |
| TC-AUTH-008  | Data-driven login (JSON DataProvider) | NORMAL   |

#### Checkout Tests (CheckoutTests.java)
| ID          | Description                              | Severity |
|-------------|------------------------------------------|----------|
| TC-CHK-001  | Add product - verify cart badge          | CRITICAL |
| TC-CHK-002  | Navigate to cart - verify contents       | CRITICAL |
| TC-CHK-003  | Remove item from cart                    | NORMAL   |
| TC-CHK-004  | End-to-end checkout flow                 | BLOCKER  |
| TC-CHK-005  | Add multiple products                    | NORMAL   |
| TC-CHK-006  | Sort by price, add cheapest              | NORMAL   |
| TC-CHK-007  | Add from product detail page             | NORMAL   |

---

## 📈 Allure Reports

### Generate and Open Report

```bash
# Run tests first
mvn clean test -Pandroid-regression

# Generate Allure report
mvn allure:report

# Open in browser
mvn allure:serve
```

### Report Location

```
target/allure-report/index.html
```

---

## 🚀 CI/CD Pipeline

The GitHub Actions pipeline (`.github/workflows/pipeline.yml`) provides:

- **Triggers**: Push, PR, scheduled nightly, manual dispatch
- **Parallel jobs**: Android & iOS run concurrently
- **Maven caching**: Faster builds
- **Allure reporting**: Auto-published to GitHub Pages
- **Artifacts**: Surefire reports and Allure results archived for 30 days

### Required GitHub Secrets

| Secret                   | Description                   |
|--------------------------|-------------------------------|
| `BROWSERSTACK_USERNAME`  | Your BrowserStack username    |
| `BROWSERSTACK_ACCESS_KEY`| Your BrowserStack access key  |

---

## 🏗 Framework Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     TEST LAYER                          │
│          AuthTests | CheckoutTests                      │
└──────────────────────┬──────────────────────────────────┘
                       │ extends
┌──────────────────────▼──────────────────────────────────┐
│                  BASE TEST                              │
│    BeforeMethod → initDriver → tearDown → quitDriver    │
└───────┬──────────────────────────────┬──────────────────┘
        │                              │
┌───────▼──────────┐        ┌──────────▼──────────────────┐
│   PAGE OBJECTS   │        │       DRIVER FACTORY        │
│  LoginPage       │        │  ThreadLocal<AppiumDriver>  │
│  HomePage        │        │  Android / iOS Capabilities │
│  CartPage        │        │  BrowserStack Hub URL       │
│  CheckoutPage    │        └─────────────────────────────┘
└──────┬───────────┘
       │
┌──────▼──────────────────────────────────────────────────┐
│               HELPERS & UTILITIES                       │
│  Gestures (W3C Actions) | WaitUtils | ConfigReader      │
│  DataProviderUtil (JSON/Excel)                          │
└─────────────────────────────────────────────────────────┘
```

---

## 👨‍💻 Contributing

1. Create a feature branch: `git checkout -b feature/your-feature`
2. Follow the Page Object pattern - add locators and actions in the page layer
3. Write TestNG test cases extending `BaseTest`
4. Add `@Epic`, `@Feature`, `@Story`, `@Severity` Allure annotations
5. Submit a PR with a description of the change

---

## 📞 Support

- BrowserStack Docs: https://www.browserstack.com/docs/app-automate
- Appium Docs: https://appium.io/docs/en/latest/
- TestNG Docs: https://testng.org/
- Allure Docs: https://allurereport.org/
