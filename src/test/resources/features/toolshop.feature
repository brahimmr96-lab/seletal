Feature: Toolshop product catalog
  As a shopper
  I want to browse the live tool catalog
  So that I can find products using the available catalog data

  Scenario: Read product data loaded from the catalog
    Given the Toolshop catalog is open
    Then the catalog should contain products with names and prices
    And the search fixture "fixtures/toolshop-search.json" is loaded
    Then the catalog should match every search case in the fixture
