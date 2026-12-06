package org.openlib.com;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OpenLibWebStepDefinitions {

    private final TestContext context;

    public OpenLibWebStepDefinitions(TestContext context) {
        this.context = context;
    }

    @Given("User is on OpenLibrary page {string}")
    public void userIsOnOpenLibraryPage(String url) {
        context.openLibPage().open(url);
    }

    @And("User sets website in {string}")
    public void userSetsWebsiteIn(String language) {
        context.openLibPage().setPageLanguage(language);
    }

    @When("User searches using title option for book {string}")
    public void userSearchesUsingTitleOptionForBook(String book) {
        context.bookTitle(book);
        context.openLibPage().searchBook(book);
    }

    @Then("User should be able to see that book {string}")
    public void userShouldBeAbleToSeeThatBook(String book) {
        String results = context.openLibPage().getSearchResult();
        assertTrue(results.contains(book),
                () -> "Expected search results to contain '" + book + "' but they were:\n" + results);
    }

    @And("User chooses book first published in {int}")
    public void userChoosesBookFirstPublishedIn(int year) {
        context.firstPublishYear(year);
        context.authorOnWebsite(context.openLibPage().getAuthorOfBookFirstPublishedIn(year));
    }

    @And("User gets the author of that book from the API")
    public void userGetsTheAuthorOfThatBookFromTheApi() throws Exception {
        assertNotNull(context.bookTitle(), "Search for a book before calling the API");
        assertNotNull(context.firstPublishYear(), "Choose a publication year before calling the API");

        String author = context.apiClient()
                .findFirstAuthor(context.bookTitle(), context.firstPublishYear())
                .orElseThrow(() -> new AssertionError("Open Library API returned no author for '"
                        + context.bookTitle() + "' first published in " + context.firstPublishYear()));
        context.authorFromApi(author);
    }

    @Then("Author from API matches author on the website")
    public void authorFromApiMatchesAuthorOnTheWebsite() {
        assertEquals(normalise(context.authorFromApi()), normalise(context.authorOnWebsite()),
                "Author returned by the API should match the author shown on the website");
    }

    private static String normalise(String name) {
        return name == null ? null : name.trim().toLowerCase(Locale.ROOT);
    }
}
