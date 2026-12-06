package org.openlib.locators;

import org.openqa.selenium.By;

/**
 * Locators for openlibrary.org, checked against the live site in December 2026.
 * <p>
 * Plain {@link By} locators are used together with explicit waits in the page actions,
 * instead of PageFactory proxies and implicit waits.
 */
public final class OpenLibPageLocators {

    private OpenLibPageLocators() {
    }

    /** Header button that opens the search dialog. */
    public static final By SEARCH_TRIGGER = By.cssSelector("button.search-bar-trigger");

    /** Custom element hosting the search dialog; its input lives inside an open shadow root. */
    public static final By SEARCH_MODAL = By.cssSelector("ol-search-modal");

    /** Search input, looked up inside the search modal's shadow root (CSS only inside shadow roots). */
    public static final By SEARCH_INPUT = By.cssSelector("input.search-input");

    public static final By SEARCH_RESULTS = By.id("searchResults");

    public static final By PAGE_ROOT = By.tagName("html");

    /** Author links inside a single search result card. */
    public static final By RESULT_AUTHOR = By.cssSelector(".bookauthor a");

    /** Language links in the page footer (always rendered, unlike the header dropdown). */
    public static By footerLanguageLink(String languageCode) {
        return By.cssSelector("#footer-links a[data-lang-id='" + languageCode + "']");
    }

    /** Search result card whose "First published in" line matches the given year. */
    public static By resultFirstPublishedIn(int year) {
        return By.xpath("//li[contains(@class,'searchResultItem')]"
                + "[.//span[normalize-space()='First published in " + year + "']]");
    }
}
