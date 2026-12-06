package org.openlib.com;

import org.openlib.actions.OpenLibPageActions;
import org.openlib.api.OpenLibraryApiClient;
import org.openlib.driver.DriverFactory;
import org.openqa.selenium.WebDriver;

/**
 * Per-scenario state shared between hooks and step definitions.
 * <p>
 * cucumber-picocontainer creates one instance per scenario and injects it into every glue class
 * that asks for it in its constructor, which replaces the previous static fields.
 */
public class TestContext {

    private WebDriver driver;
    private OpenLibPageActions openLibPage;
    private final OpenLibraryApiClient apiClient = new OpenLibraryApiClient();

    private String bookTitle;
    private Integer firstPublishYear;
    private String authorOnWebsite;
    private String authorFromApi;

    void startBrowser() {
        driver = DriverFactory.createChromeDriver();
        openLibPage = new OpenLibPageActions(driver);
    }

    void quitBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    WebDriver driver() {
        return driver;
    }

    OpenLibPageActions openLibPage() {
        return openLibPage;
    }

    OpenLibraryApiClient apiClient() {
        return apiClient;
    }

    String bookTitle() {
        return bookTitle;
    }

    void bookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    Integer firstPublishYear() {
        return firstPublishYear;
    }

    void firstPublishYear(int firstPublishYear) {
        this.firstPublishYear = firstPublishYear;
    }

    String authorOnWebsite() {
        return authorOnWebsite;
    }

    void authorOnWebsite(String authorOnWebsite) {
        this.authorOnWebsite = authorOnWebsite;
    }

    String authorFromApi() {
        return authorFromApi;
    }

    void authorFromApi(String authorFromApi) {
        this.authorFromApi = authorFromApi;
    }
}
