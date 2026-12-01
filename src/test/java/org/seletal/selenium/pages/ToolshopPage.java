package org.seletal.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

public class ToolshopPage {
    private static final String DEFAULT_URL = "https://practicesoftwaretesting.com/";
    private static final By PRODUCT_CARDS = By.cssSelector("a[data-test^='product-']");
    private static final By PRODUCT_NAME = By.cssSelector("[data-test='product-name']");
    private static final By PRODUCT_PRICE = By.cssSelector("[data-test='product-price']");
    private static final By OUT_OF_STOCK = By.cssSelector("[data-test='out-of-stock']");
    private static final By SEARCH_INPUT = By.cssSelector("[data-test='search-query']");
    private static final By SEARCH_BUTTON = By.cssSelector("[data-test='search-submit']");
    private static final By SEARCH_RESET = By.cssSelector("[data-test='search-reset']");
    private static final By SORT_SELECT = By.cssSelector("[data-test='sort']");
    private static final By NEXT_PAGE = By.cssSelector("[data-test='pagination-next']");
    private static final By PREVIOUS_PAGE = By.cssSelector("[data-test='pagination-prev']");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public ToolshopPage(WebDriver driver) {
        this(driver, System.getProperty("baseUrl", DEFAULT_URL));
    }

    public ToolshopPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open() {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(PRODUCT_CARDS));
    }

    public List<Product> products() {
        return driver.findElements(PRODUCT_CARDS).stream()
            .map(this::readProduct)
            .toList();
    }

    public Optional<Product> findProduct(String name) {
        return products().stream()
            .filter(product -> product.name().equalsIgnoreCase(name))
            .findFirst();
    }

    public void search(String query) {
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
        if (searchInput.getDomProperty("value").equals(query)) {
            return;
        }
        refreshCatalog(() -> {
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_INPUT));
            input.clear();
            input.sendKeys(query);
            driver.findElement(SEARCH_BUTTON).click();
        });
    }

    public void clearSearch() {
        WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
        if (searchInput.getDomProperty("value").isBlank()) {
            return;
        }
        refreshCatalog(() -> wait.until(ExpectedConditions.elementToBeClickable(SEARCH_RESET)).click());
    }

    public void sortBy(String visibleOption) {
        Select sortSelect = new Select(wait.until(ExpectedConditions.elementToBeClickable(SORT_SELECT)));
        if (sortSelect.getFirstSelectedOption().getText().trim().equals(visibleOption)) {
            return;
        }
        refreshCatalog(() -> new Select(wait.until(ExpectedConditions.elementToBeClickable(SORT_SELECT)))
            .selectByVisibleText(visibleOption));
    }

    public void filterByCategory(String categoryName) {
        toggleFilter("category_id", categoryName);
    }

    public void filterByBrand(String brandName) {
        toggleFilter("brand_id", brandName);
    }

    public void showEcoFriendlyOnly() {
        WebElement checkbox = wait.until(
            ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='eco-friendly-filter']"))
        );
        if (!checkbox.isSelected()) {
            refreshCatalog(checkbox::click);
        }
    }

    public void nextPage() {
        refreshCatalog(() -> wait.until(ExpectedConditions.elementToBeClickable(NEXT_PAGE)).click());
    }

    public void previousPage() {
        refreshCatalog(() -> wait.until(ExpectedConditions.elementToBeClickable(PREVIOUS_PAGE)).click());
    }

    public void openProduct(String name) {
        WebElement card = driver.findElements(PRODUCT_CARDS).stream()
            .filter(product -> product.findElement(PRODUCT_NAME).getText().trim().equalsIgnoreCase(name))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("Product is not visible in the catalog: " + name));
        card.click();
    }

    private void toggleFilter(String inputName, String labelText) {
        WebElement checkbox = driver.findElements(By.cssSelector("input[name='" + inputName + "']")).stream()
            .filter(input -> input.findElement(By.xpath("..")).getText().trim().equalsIgnoreCase(labelText))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException(
                "No " + inputName + " filter is available with label: " + labelText
            ));

        if (!checkbox.isSelected()) {
            WebElement label = checkbox.findElement(By.xpath(".."));
            refreshCatalog(label::click);
        }
    }

    private void refreshCatalog(Runnable action) {
        List<String> currentProductIds = productIds();
        action.run();
        wait.until(driver -> !productIds().equals(currentProductIds));
    }

    private List<String> productIds() {
        List<?> ids = (List<?>) ((JavascriptExecutor) driver).executeScript(
            "return Array.from(document.querySelectorAll(\"a[data-test^='product-']\"))"
                + ".map(card => card.getAttribute('data-test'));"
        );
        return ids.stream()
            .map(String::valueOf)
            .toList();
    }

    private Product readProduct(WebElement card) {
        String testId = card.getDomAttribute("data-test");
        String productId = testId.startsWith("product-") ? testId.substring("product-".length()) : testId;
        String name = card.findElement(PRODUCT_NAME).getText().trim();
        String price = card.findElement(PRODUCT_PRICE).getText().trim();
        boolean inStock = card.findElements(OUT_OF_STOCK).isEmpty();
        return new Product(productId, name, price, inStock, card.getDomProperty("href"));
    }

    public record Product(String id, String name, String price, boolean inStock, String url) {
    }
}
