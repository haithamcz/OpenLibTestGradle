package org.openlib.actions;

import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;

import static org.openlib.locators.OpenLibPageLocators.PAGE_ROOT;
import static org.openlib.locators.OpenLibPageLocators.RESULT_AUTHOR;
import static org.openlib.locators.OpenLibPageLocators.SEARCH_INPUT;
import static org.openlib.locators.OpenLibPageLocators.SEARCH_MODAL;
import static org.openlib.locators.OpenLibPageLocators.SEARCH_RESULTS;
import static org.openlib.locators.OpenLibPageLocators.SEARCH_TRIGGER;
import static org.openlib.locators.OpenLibPageLocators.footerLanguageLink;
import static org.openlib.locators.OpenLibPageLocators.resultFirstPublishedIn;

/**
 * User actions on openlibrary.org. Methods return what they read from the page;
 * assertions live in the step definitions.
 */
public class OpenLibPageActions {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    private static final Map<String, String> LANGUAGE_CODES = Map.of(
            "english", "en",
            "spanish", "es");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public OpenLibPageActions(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    public void open(String url) {
        driver.get(url);
    }

    /**
     * Switches the site language using the footer language links. The site reloads after the
     * click, so we wait for the {@code <html lang>} attribute rather than reusing old elements.
     */
    public void setPageLanguage(String language) {
        String code = LANGUAGE_CODES.get(language.toLowerCase(Locale.ROOT));
        if (code == null) {
            throw new IllegalArgumentException("Unsupported language: " + language
                    + ". Supported: " + LANGUAGE_CODES.keySet());
        }
        if (code.equals(currentPageLanguage())) {
            return;
        }
        wait.until(ExpectedConditions.elementToBeClickable(footerLanguageLink(code))).click();
        wait.until(ExpectedConditions.attributeToBe(PAGE_ROOT, "lang", code));
    }

    public String currentPageLanguage() {
        return driver.findElement(PAGE_ROOT).getDomAttribute("lang");
    }

    /**
     * Opens the header search dialog, types the title into the input inside the dialog's
     * shadow DOM and submits it, then waits for the results page.
     */
    public void searchBook(String title) {
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_TRIGGER)).click();

        WebElement modal = wait.until(ExpectedConditions.presenceOfElementLocated(SEARCH_MODAL));
        WebElement input = wait.until(d -> {
            try {
                SearchContext shadowRoot = modal.getShadowRoot();
                WebElement candidate = shadowRoot.findElement(SEARCH_INPUT);
                return candidate.isDisplayed() ? candidate : null;
            } catch (NoSuchElementException notRenderedYet) {
                return null;
            }
        });
        input.sendKeys(title, Keys.ENTER);

        wait.until(ExpectedConditions.urlContains("/search"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_RESULTS));
    }

    public String getSearchResult() {
        return driver.findElement(SEARCH_RESULTS).getText();
    }

    /**
     * Finds the search result first published in the given year and returns its first author,
     * as shown on the results page.
     * <p>
     * The author is read from the result card rather than by opening the book page, because
     * Open Library shows a human-verification page to automated browsers on book pages.
     */
    public String getAuthorOfBookFirstPublishedIn(int year) {
        WebElement result = wait.until(ExpectedConditions.visibilityOfElementLocated(resultFirstPublishedIn(year)));
        return result.findElement(RESULT_AUTHOR).getText().trim();
    }
}
