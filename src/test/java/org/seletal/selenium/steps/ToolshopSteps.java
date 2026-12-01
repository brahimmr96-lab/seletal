package org.seletal.selenium.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.seletal.selenium.pages.ToolshopPage;
import org.seletal.selenium.support.TestContext;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ToolshopSteps {
    private final TestContext context;
    private ToolshopPage toolshopPage;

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

    @When("I search the catalog for {string}")
    public void searchCatalog(String query) {
        toolshopPage.search(query);
    }

    @Then("every visible product name should contain {string}")
    public void visibleProductsShouldMatchSearch(String query) {
        List<ToolshopPage.Product> products = toolshopPage.products();
        assertFalse("Expected matching products for search: " + query, products.isEmpty());
        assertTrue(
            "Expected all visible product names to contain: " + query,
            products.stream().allMatch(product -> product.name().toLowerCase().contains(query.toLowerCase()))
        );
    }
}
