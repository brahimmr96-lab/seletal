package org.seletal.selenium.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.seletal.selenium.pages.ExamplePage;
import org.seletal.selenium.support.TestContext;

import static org.junit.Assert.assertTrue;

public class ExamplePageSteps {
    private final TestContext context;
    private ExamplePage examplePage;

    public ExamplePageSteps(TestContext context) {
        this.context = context;
    }

    @Given("the Example Domain page is open")
    public void openExampleDomainPage() {
        String baseUrl = System.getProperty("baseUrl", "https://example.com");
        examplePage = new ExamplePage(context.getDriver(), baseUrl);
        examplePage.open();
    }

    @Then("the page heading should be {string}")
    public void pageHeadingShouldBe(String expectedHeading) {
        assertTrue(
            "Expected page heading to contain: " + expectedHeading,
            examplePage.heading().contains(expectedHeading)
        );
    }
}
