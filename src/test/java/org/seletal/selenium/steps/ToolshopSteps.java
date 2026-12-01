package org.seletal.selenium.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.seletal.selenium.pages.ToolshopPage;
import org.seletal.selenium.support.TestContext;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ToolshopSteps {
    private final TestContext context;
    private ToolshopPage toolshopPage;
    private ToolshopSearchFixture searchFixture;

    public ToolshopSteps(TestContext context) {
        this.context = context;
    }

    @Given("the Toolshop catalog is open")
    public void openToolshopCatalog() {
        toolshopPage = new ToolshopPage(context.getDriver());
        toolshopPage.open();
    }

    @Then("the catalog should contain products with names and prices")
    public void catalogShouldContainProductsWithNamesAndPrices() {
        List<ToolshopPage.Product> products = toolshopPage.products();
        assertFalse("Expected products to load from the live catalog", products.isEmpty());
        assertTrue(
            "Expected every visible product to have a name and price",
            products.stream().allMatch(product -> !product.name().isBlank() && !product.price().isBlank())
        );
    }

    @And("the search fixture {string} is loaded")
    public void loadSearchFixture(String fixturePath) {
        String resourcePath = "fixtures/" + fixturePath.replaceFirst("^fixtures/", "");
        try (InputStream fixture = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (fixture == null) {
                throw new IllegalArgumentException("Search fixture not found on the classpath: " + resourcePath);
            }
            searchFixture = new ObjectMapper().readValue(fixture, ToolshopSearchFixture.class);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read search fixture: " + resourcePath, exception);
        }
    }

    @Then("the catalog should match every search case in the fixture")
    public void catalogShouldMatchFixtureSearchCases() {
        if (searchFixture == null) {
            throw new IllegalStateException("A search fixture must be loaded first.");
        }
        if (searchFixture.searches() == null || searchFixture.searches().isEmpty()) {
            throw new IllegalArgumentException("The search fixture must contain at least one search case.");
        }

        for (int index = 0; index < searchFixture.searches().size(); index++) {
            ToolshopSearchCase searchCase = searchFixture.searches().get(index);
            if (searchCase == null || searchCase.query() == null || searchCase.query().isBlank()
                || searchCase.expectedNameContains() == null || searchCase.expectedNameContains().isBlank()) {
                throw new IllegalArgumentException(
                    "Each fixture search case requires non-empty query and expectedNameContains values."
                );
            }
            if (index > 0) {
                toolshopPage.clearSearch();
            }
            toolshopPage.search(searchCase.query());
            List<ToolshopPage.Product> products = toolshopPage.products();
            assertFalse("Expected products for fixture query: " + searchCase.query(), products.isEmpty());
            assertTrue(
                "Expected every product for query '%s' to contain '%s'"
                    .formatted(searchCase.query(), searchCase.expectedNameContains()),
                products.stream().allMatch(product ->
                    product.name().toLowerCase().contains(searchCase.expectedNameContains().toLowerCase()))
            );
        }
    }

    public record ToolshopSearchFixture(List<ToolshopSearchCase> searches) {
    }

    public record ToolshopSearchCase(String query, String expectedNameContains) {
    }
}
