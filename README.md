# juice-shop-automation

UI test automation for [OWASP Juice Shop](https://owasp-juice.shop): **Java 25**, **Gradle
(Kotlin DSL)**, **Playwright Java**, **JUnit 6**, **Allure 3**, **prek**, **GitHub Actions**.

Every selector, route, i18n string, API contract and price used by this suite was verified against
the Juice Shop **v20.5.0** markup (`frontend/src/app/...`) and configuration (`config/default.yml`).
Two catalog scenarios that the current UI does not implement (category filter, sorting) are kept as
`@Disabled` placeholders pending validation against a future UI.

## Layout

```
src/test/java/com/juiceshop/
├── config/       TestConfig, BrowserConfig, Props          (application settings)
├── core/         BrowserFactory, PlaywrightManager,        (browser lifecycle)
│                 BasePage, BaseTest
├── extensions/   PlaywrightExtension,                      (JUnit 6 lifecycle +
│                 AllureScreenshotExtension                  failure attachments)
├── components/   navbar, side menu, search, cookie
│                 consent, snack-bar notification
├── pages/        home, login, registration, search,
│                 product, basket, checkout
├── tests/        navigation, search, authentication,
│                 basket, products, checkout, validation,
│                 compliance (ru-compliance), unit
├── testdata/     TestUser, ProductData, AddressData, CardData
└── utils/        TestApi (REST seed data), TestDataFactory, Money
```

- **Every test gets its own browser** (`PlaywrightExtension`), so tests run fully isolated and in
  parallel (classes concurrently, `junit-platform.properties`).
- **Browser lifecycle and failure reporting live in JUnit extensions**, not in `BaseTest`.
  On failure, `AllureScreenshotExtension` attaches a full-page screenshot and the page source.
- **Test data is seeded through the REST API** (`/api/Users`, `/api/Addresss`, `/api/Cards`) so the
  UI suites stay short and do not depend on leaked demo credentials.

## Running

```bash
# 1. Start the application under test
docker run --rm -p 3000:3000 bkimminich/juice-shop:v20.5.0

# 2. One-time: download the Chromium build
./gradlew installBrowsers

# 3. Run everything
./gradlew test

# Useful variants
./gradlew businessTests        # business quality suite (excludes ru-compliance)
./gradlew quickTest            # framework unit checks, no app required

# 4. Report
npx allure@3.34.1 generate ./build/allure-results --output ./allure-report --clean
npx allure@3.34.1 open ./allure-report
```

Configuration lives in `src/test/resources/application.properties`; any key can be overridden on
the command line, e.g. `./gradlew test -Dapp.baseUrl=http://localhost:3000
-Dbrowser.headless=false`.

## Scenarios

| Suite | IDs |
| --- | --- |
| Navigation | NAV-001 … NAV-005 |
| Search | SRC-001 … SRC-006 |
| Authentication | AUTH-001 … AUTH-006 |
| Security · Broken Authentication | AUTH-007, AUTH-008 (`@Tag("security")`, critical severity) |
| Basket | BSK-001 … BSK-008 |
| Product catalog | PRD-001 … PRD-006 (PRD-004, PRD-005 `@Disabled`) |
| Checkout | CHK-001 … CHK-007 |
| Security · Improper Input Validation | VAL-001, VAL-002 (`@Tag("validation")`) |
| RU compliance (joke edition) | RU-001 … RU-003 (`@Tag("ru-compliance")`) |

RU-001 checks that the language menu offers Russian; RU-002 that the privacy policy page is
publicly reachable; RU-003 that the cookie banner can be dismissed ("Me want it!") without being
forced to accept. Checking that a privacy policy exists does **not** prove that personal data is
stored in Russia — that requires infrastructure verification, not Playwright.

## Quality metrics

| Metric | Where it comes from |
| --- | --- |
| Test pass rate | Allure report (Passed / Executed) |
| Critical flow coverage | Allure suites vs. the scenario table above |
| Requirement coverage | Allure suites vs. the scenario table above |
| Automation coverage | scenario IDs implemented / identified |
| UI failure rate | Allure report, `ui` tag |
| Defect density, regression stability, defect leakage | issue tracker + historical Allure trends (history is persisted by CI between runs) |
| ru-compliance observations | excluded from the business score: `./gradlew businessTests` |

## Quality pipeline

| Stage | Hook / job | What runs |
| --- | --- | --- |
| pre-commit | `prek` | trailing whitespace, end-of-file fixer, Spotless format, compile |
| pre-push | `prek` | compile, Checkstyle, framework unit tests |
| PR / main | `quality-checks.yml` | Spotless check, Checkstyle, compile, unit tests |
| PR / main | `ui-tests.yml` | Juice Shop v20.5.0 in Docker, full Playwright suite, Allure report |
| main push | `ui-tests.yml` | report additionally published to GitHub Pages |

All GitHub Actions are pinned by commit SHA; all dependencies are pinned to exact versions
(JUnit BOM 6.1.3, Playwright 1.66.0, Allure BOM 3.2.0, Gradle 9.9.4, Checkstyle 14.5.0,
Spotless 8.12.0 + google-java-format 1.36.1, Allure CLI 3.34.1).

Enable the hooks once per clone:

```bash
prek install
prek install --hook-type pre-push
```
