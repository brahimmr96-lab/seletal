package org.seletal.selenium.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Locale;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        String browser = System.getProperty("browser", "chrome").toLowerCase(Locale.ROOT);
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        String gridUrl = System.getProperty("grid.url");

        return switch (browser) {
            case "chrome" -> createChromeDriver(headless, gridUrl);
            case "firefox" -> createFirefoxDriver(headless, gridUrl);
            default -> throw new IllegalArgumentException(
                "Unsupported browser '%s'. Supported browsers are chrome and firefox.".formatted(browser)
            );
        };
    }

    private static WebDriver createChromeDriver(boolean headless, String gridUrl) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--disable-dev-shm-usage");
        }
        if (gridUrl != null && !gridUrl.isBlank()) {
            return createRemoteDriver(gridUrl, options);
        }
        if (Boolean.getBoolean("chrome.noSandbox")) {
            options.addArguments("--no-sandbox");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefoxDriver(boolean headless, String gridUrl) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        if (gridUrl != null && !gridUrl.isBlank()) {
            return createRemoteDriver(gridUrl, options);
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver createRemoteDriver(String gridUrl, Capabilities options) {
        try {
            URI uri = URI.create(gridUrl.trim());
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null) {
                throw new IllegalArgumentException(
                    "Invalid grid.url '%s'. Use an absolute HTTP or HTTPS URL.".formatted(gridUrl)
                );
            }
            return new RemoteWebDriver(uri.toURL(), options);
        } catch (MalformedURLException exception) {
            throw new IllegalArgumentException("Invalid Selenium Grid URL: " + gridUrl, exception);
        }
    }
}
