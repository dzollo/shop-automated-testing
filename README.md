# Juice Shop Automation

UI test automation for [OWASP Juice Shop](https://owasp-juice.shop), built with **Java 25**, **Gradle (Kotlin DSL)**, **Playwright Java**, **JUnit 6**, **Allure 3**, **prek**, and **GitHub Actions**.

The test suite targets **OWASP Juice Shop v20.5.0**. Selectors, routes, internationalization strings, API contracts, and prices have been verified against the corresponding application version.

Two catalog scenarios that are not currently implemented in the UI (category filtering and sorting) are retained as `@Disabled` tests pending validation against a future application version.

## Project structure

```text
src/test/java/com/juiceshop/
├── config/       TestConfig, BrowserConfig, Props
├── core/         BrowserFactory, PlaywrightManager,
│                 BasePage, BaseTest
├── extensions/   PlaywrightExtension,
│                 AllureScreenshotExtension
├── components/   Navbar, side menu, search,
│                 cookie consent, snack-bar notification
├── pages/        Home, login, registration, search,
│                 product, basket, checkout
├── tests/
│   ├── navigation/
│   ├── search/
│   ├── authentication/
│   ├── basket/
│   ├── products/
│   ├── checkout/
│   ├── validation/
│   ├── compliance/
│   └── unit/
├── testdata/     TestUser, ProductData, AddressData,
│                 CardData
└── utils/        TestApi, TestDataFactory, Money
```

## Architecture and test isolation

- **Browser isolation:** Each UI test receives its own browser instance through `PlaywrightExtension`.
- **Parallel execution:** Test classes run concurrently using JUnit's parallel execution configuration.
- **Lifecycle management:** Browser startup and cleanup are handled by JUnit extensions rather than the test base class.
- **Failure diagnostics:** `AllureScreenshotExtension` attaches a full-page screenshot and page source when a UI test fails.
- **API-assisted test data:** Test users, addresses, and payment cards are seeded through the Juice Shop REST API (`/api/Users`, `/api/Addresss`, `/api/Cards`).
- **Reusable components:** Page objects and UI components encapsulate navigation, selectors, and common interactions.

## Getting started

### Prerequisites

- Java 25
- Docker
- Node.js and npm (for Allure CLI through `npx`)
- Git

### 1. Start Juice Shop

```bash
docker run --rm -p 3000:3000 bkimminich/juice-shop:v20.5.0
```

### 2. Install Playwright browsers

```bash
./gradlew installBrowsers
```

### 3. Run the test suites

```bash
# Run all tests
./gradlew test

# Run business tests (excludes RU-specific UI checks)
./gradlew businessTests

# Run framework unit tests without a running application
./gradlew quickTest
```

### 4. Generate and open the Allure report

```bash
npx allure@3.34.1 generate ./build/allure-results --output ./allure-report --clean

npx allure@3.34.1 open ./allure-report
```

## Configuration

Application and browser settings are stored in:

```text
src/test/resources/application.properties
```

System properties can override the configured defaults.

For example:

```bash
./gradlew test \
  -Dapp.baseUrl=http://localhost:3000 \
  -Dbrowser.headless=false
```

## Test coverage

| Suite                        | Scenario IDs        | Description                                  |
| ---------------------------- | ------------------- | -------------------------------------------- |
| Navigation                   | NAV-001 – NAV-005   | Application navigation and routing           |
| Search                       | SRC-001 – SRC-006   | Search behavior and state                    |
| Authentication               | AUTH-001 – AUTH-006 | Login, logout, and session behavior          |
| Broken Authentication        | AUTH-007 – AUTH-008 | Authentication security checks               |
| Basket                       | BSK-001 – BSK-008   | Basket operations and totals                 |
| Product Catalog              | PRD-001 – PRD-006   | Product display and catalog behavior         |
| Checkout                     | CHK-001 – CHK-007   | Checkout and order completion                |
| Input Validation             | VAL-001 – VAL-002   | Malformed input and search security          |
| Russian Federation UI Checks | RU-001 – RU-003     | Language, privacy policy, and cookie consent |
| Framework Unit Tests         | —                   | Configuration, test data, and money parsing  |

### Disabled scenarios

The following catalog scenarios are intentionally disabled because the current UI does not implement the corresponding functionality:

- `PRD-004` — Category filtering
- `PRD-005` — Product sorting

They remain documented as placeholders and are not counted as implemented coverage.

### Russian Federation UI observations

The RU-specific scenarios cover:

- `RU-001` — Russian language availability in the language menu.
- `RU-002` — Public accessibility of the privacy policy page.
- `RU-003` — Dismissal of the cookie banner without forced acceptance.

These tests verify observable UI behavior only. They do not establish where personal data is stored or whether an application complies with Russian data-localization requirements.

The RU-specific suite is excluded from the business test score through the `ru-compliance` tag.

## Allure reporting

The suite uses Allure labels to organize test results:

- **Epic:** OWASP Juice Shop (inherited from `BaseTest` for UI tests).
- **Feature:** Application functionality or framework area.
- **Story:** Individual test scenario grouping.
- **Severity:** Relative impact of a failing scenario.
- **Tags:** JUnit categories such as `ui`, `security`, `validation`, and `ru-compliance`.

Failure diagnostics include screenshots and page source attachments to help investigate UI failures.

## Quality metrics

| Metric                   | Measurement                                                        |
| ------------------------ | ------------------------------------------------------------------ |
| Test pass rate           | Passed tests / executed tests                                      |
| Critical flow coverage   | Implemented critical scenarios / identified critical scenarios     |
| Requirement coverage     | Requirements mapped to automated tests / identified requirements   |
| Automation coverage      | Implemented automated scenarios / identified automation candidates |
| UI failure rate          | Failed UI tests / executed UI tests                                |
| Regression stability     | Historical test results across CI runs                             |
| Defect density           | Defects relative to the defined project scope                      |
| Defect leakage           | Defects discovered after release relative to total defects         |
| RU-specific observations | Reported separately from business test results                     |

Historical metrics such as regression stability, defect density, and defect leakage require persisted CI history and issue-tracker data. They cannot be derived from a single Allure report.

## CI/CD pipeline

GitHub Actions runs quality checks and UI tests independently.

| Stage               | Workflow / Hook      | Checks                                                             |
| ------------------- | -------------------- | ------------------------------------------------------------------ |
| Pre-commit          | `prek`               | Trailing whitespace, end-of-file formatting, Spotless, compilation |
| Pre-push            | `prek`               | Compilation, Checkstyle, framework unit tests                      |
| Pull request / main | `quality-checks.yml` | Spotless, Checkstyle, compilation, unit tests                      |
| Pull request / main | `ui-tests.yml`       | Juice Shop Docker container, Playwright UI tests, Allure report    |
| Main branch push    | `ui-tests.yml`       | Allure report publication to GitHub Pages                          |

GitHub Actions are pinned by commit SHA, and project dependencies are pinned to exact versions.

### Dependency versions

| Component          | Version |
| ------------------ | ------: |
| Java               |      25 |
| Gradle             |   9.9.4 |
| JUnit BOM          |   6.1.3 |
| Playwright Java    |  1.66.0 |
| Allure BOM         |   3.2.0 |
| Allure CLI         |  3.34.1 |
| Checkstyle         |  14.5.0 |
| Spotless           |  8.12.0 |
| google-java-format |  1.36.1 |
| Juice Shop         | v20.5.0 |

## Git hooks

Install the repository hooks once per clone:

```bash
prek install
prek install --hook-type pre-push
```

These hooks run the configured checks locally before changes are committed or pushed.

## Project goals

- Maintain reliable and isolated UI tests.
- Validate important Juice Shop business workflows.
- Exercise selected security-related behaviors.
- Keep test data independent and reproducible.
- Produce actionable Allure reports with useful failure diagnostics.
- Run automated quality checks and regression tests through CI/CD.
