Feature: AC test for OpenLibrary page
  Cross-checks what the Open Library website shows against its public search API.

  Background:
    Given User is on OpenLibrary page "https://openlibrary.org/"
    And User sets website in "English"

  @MatchAPIResponse
  Scenario: Match API response
    When User searches using title option for book "Life with Picasso"
    Then User should be able to see that book "Life with Picasso"
    When User chooses book first published in 1964
    And User gets the author of that book from the API
    Then Author from API matches author on the website
