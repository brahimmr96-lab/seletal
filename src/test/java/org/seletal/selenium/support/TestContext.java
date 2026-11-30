package org.seletal.selenium.support;

import org.openqa.selenium.WebDriver;

public class TestContext {
    private WebDriver driver;

    public void startBrowser() {
        driver = DriverFactory.createDriver();
    }

    public WebDriver getDriver() {
        if (driver == null) {
            throw new IllegalStateException("The browser has not been started for this scenario.");
        }
        return driver;
    }

    public void stopBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
