package org.openlib.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Creates browser sessions.
 * <p>
 * Selenium Manager (built into Selenium since 4.6) downloads a matching chromedriver automatically,
 * so no driver binary or {@code webdriver.chrome.driver} property is needed.
 * <p>
 * Headless mode is on when {@code -Dheadless=true} is passed, or by default when the {@code CI}
 * environment variable is {@code true} (as it is on GitHub Actions).
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createChromeDriver() {
        ChromeOptions options = new ChromeOptions();
        if (isHeadless()) {
            options.addArguments("--headless");
        }
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }

    static boolean isHeadless() {
        String defaultValue = String.valueOf("true".equalsIgnoreCase(System.getenv("CI")));
        return Boolean.parseBoolean(System.getProperty("headless", defaultValue));
    }
}
