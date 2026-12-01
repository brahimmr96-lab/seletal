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

## Toolshop page model

`ToolshopPage` models the live catalog at
`https://practicesoftwaretesting.com/`. Product data is read from the currently
rendered catalog at runtime; product IDs, names, prices, and stock status are
not hard-coded. The model supports searching, sorting, category and brand
filters, eco-friendly filtering, pagination, and opening a product by name.
`ToolshopPage.Product` provides each visible product's ID, name, price, stock
status, and URL.

The base URL can be overridden with `-DbaseUrl=...`. The Toolshop scenario loads
search cases from `src/test/resources/fixtures/toolshop-search.json`, so test
queries and expected product-name fragments can be changed without editing
step definitions or the feature.

## Run against Selenium Grid

Start a local Selenium Grid with Chrome. The Grid endpoint is published only on
localhost:

```sh
docker compose up -d
```

Run tests against the Grid instead of starting a local browser:

```sh
mvn test -Dbrowser=chrome -Dgrid.url=http://localhost:4444/wd/hub
```

Use `-Dbrowser=firefox` with a Grid that has Firefox nodes. When `grid.url` is
unset or blank, tests continue to start a local browser as before.

## Run on Jenkins

Build the Jenkins inbound-agent image, which includes Java 21, Maven, Chrome,
and the Allure 3.16.0 CLI:

```sh
docker build -t seletal/jenkins-agent:latest .
```

The Jenkins inbound node is named `SelaTal-Docker` and uses the label
`selenium-docker`. Start its container with the node secret from Jenkins:

```sh
docker run -d \
  --name seletal-jenkins-agent \
  --restart unless-stopped \
  --add-host host.docker.internal:host-gateway \
  -e JENKINS_URL=http://host.docker.internal:8080/ \
  -e JENKINS_AGENT_NAME=SelaTal-Docker \
  -e JENKINS_SECRET=YOUR_AGENT_SECRET \
  -e JENKINS_WEB_SOCKET=true \
  -e JENKINS_AGENT_WORKDIR=/home/jenkins/agent \
  seletal/jenkins-agent:latest
```

Start the Grid service on the Docker host with `docker compose up -d` before
running the Jenkins pipeline. Connect the agent to the Grid's private Docker
network once:

```sh
docker network connect seletal-grid seletal-jenkins-agent
```

For a newly created agent container, also pass `--network seletal-grid` to its
`docker run` command. The Jenkins agent and Grid communicate privately using
`selenium-grid:4444`; only localhost can reach the published Grid port. The
`Jenkinsfile` schedules tests on that labeled agent against the Grid and
publishes Surefire reports and an interactive Allure report. Install the
**Allure Report** Jenkins plugin. The agent image provides the Allure 3 CLI on
`PATH`, as required by the pipeline's `allureVersion: '3'` setting. Cucumber
writes Allure results to `target/allure-results`, which the pipeline publishes.
Cucumber also generates
`target/cucumber-report.html` (visual report)
and `target/cucumber-report.json`; both are archived as artifacts on each
Jenkins build. Open the build's **Artifacts** page and select
`cucumber-report.html` to view the report. The HTML is rendered from Cucumber's
JSON results as static HTML and CSS so it displays under Jenkins' artifact
content-security policy without requiring JavaScript.

## Project layout

- `src/test/resources/features` - Cucumber feature files
- `src/test/java/org/seletal/selenium/steps` - step definitions and browser hooks
- `src/test/java/org/seletal/selenium/pages` - page objects
- `src/test/java/org/seletal/selenium/support` - WebDriver factory and scenario context
- `src/test/java/org/seletal/selenium/runner` - JUnit Cucumber runner
