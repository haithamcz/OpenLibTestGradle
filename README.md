# OpenLibTestGradle

[![UI and API tests](https://github.com/haithamcz/OpenLibTestGradle/actions/workflows/tests.yml/badge.svg)](https://github.com/haithamcz/OpenLibTestGradle/actions/workflows/tests.yml)

A BDD test automation framework for web applications and REST APIs, using Cucumber and Selenium WebDriver
on the JUnit Platform.

The test opens [openlibrary.org](https://openlibrary.org/), sets the site language to English, searches for a
book and reads the author of the edition first published in a given year. It then calls the Open Library
search API for the same title and year, and checks that the author returned by the API matches what the
website shows.

## Tech stack

| Tool                         | Version |
|------------------------------|---------|
| Java                         | 21      |
| Gradle (wrapper)             | 9.9.3   |
| Selenium WebDriver           | 4.54.0  |
| Cucumber JVM                 | 8.1.0   |
| JUnit Platform (Suite)       | 6.1.3   |
| cucumber-picocontainer (DI)  | 8.1.0   |
| Java HTTP client + org.json  | JDK 21 / 20260814 |

## Prerequisites

- JDK 17 or newer to run Gradle. If JDK 21 isn't installed, Gradle downloads it automatically (toolchains).
- Google Chrome. Selenium Manager downloads a matching ChromeDriver, so no driver setup is needed.
- IntelliJ IDEA (with the Cucumber for Java plugin) or Eclipse, if you want to run from an IDE.

## Running tests

From the project directory:

```bash
./gradlew test                                      # run all scenarios with a visible browser
./gradlew test -Dheadless=true                      # run headless
./gradlew test -Dcucumber.filter.tags=@MatchAPIResponse
./gradlew test -Dcucumber.publish.enabled=true      # also publish the report to reports.cucumber.io
```

Tests run headless by default on CI (when the `CI` environment variable is `true`).

You can also run the `RunCucumberTest` class, or the feature file `src/test/resources/features/OpenLib.feature`,
directly from IntelliJ IDEA. Both use the settings in `src/test/resources/cucumber.properties`.

## Reports

- Cucumber HTML report, with a screenshot of the final page of each scenario: `build/reports/cucumber/cucumber.html`
- Gradle test report: `build/reports/tests/test/index.html`

On GitHub Actions both reports are uploaded as the `test-reports` artifact of each run.

## Project structure

`src/main/java/org/openlib`

- `driver/DriverFactory` creates the Chrome session (headless switch, window size).
- `locators/OpenLibPageLocators` holds the page locators, including the search box inside the search dialog's shadow DOM.
- `actions/OpenLibPageActions` holds the user actions used by the step definitions, using explicit waits.
- `api/OpenLibraryApiClient` calls the Open Library search API with the JDK's built-in HTTP client.

`src/test/java/org/openlib/com`

- `RunCucumberTest` is the JUnit Platform suite that runs the feature files.
- `OpenLibWebStepDefinitions` holds the step definitions for the feature file.
- `Hooks` starts the browser before each scenario, attaches a screenshot and closes the browser afterwards.
- `TestContext` holds per-scenario state, shared between hooks and steps through constructor injection (PicoContainer).

`src/test/resources`

- `features/OpenLib.feature` is the scenario.
- `cucumber.properties` sets glue, report plugins and publishing.
- `junit-platform.properties` lets features run only through `RunCucumberTest`.

## Notes

- Open Library shows a human-verification page to automated browsers on individual book pages, so the test
  reads the author from the search result card instead of opening the book page.
- The tests run against the live site, so a weekly scheduled run on GitHub Actions catches changes to the site.
