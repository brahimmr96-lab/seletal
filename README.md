# Selenium Cucumber

Java 17 test automation project using Selenium WebDriver, Cucumber, and the Page Object Model.

## Requirements

- Java 17 or newer
- Maven 3.8 or newer
- Chrome (default) or Firefox installed

Selenium Manager resolves the browser driver automatically.

## Run the example

```sh
mvn test
```

The sample scenario opens `https://example.com` and checks its heading. Browser and URL can be overridden:

```sh
mvn test -Dbrowser=firefox -DbaseUrl=https://example.com -Dheadless=false
```

Supported `browser` values are `chrome` and `firefox`. Headless mode defaults to `true`.

## Project layout

- `src/test/resources/features` - Cucumber feature files
- `src/test/java/org/seletal/selenium/steps` - step definitions and browser hooks
- `src/test/java/org/seletal/selenium/pages` - page objects
- `src/test/java/org/seletal/selenium/support` - WebDriver factory and scenario context
- `src/test/java/org/seletal/selenium/runner` - JUnit Cucumber runner
