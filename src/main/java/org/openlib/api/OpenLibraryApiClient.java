package org.openlib.api;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * Minimal client for the Open Library search API (https://openlibrary.org/dev/docs/api/search),
 * using the JDK's built-in HTTP client.
 */
public class OpenLibraryApiClient {

    private static final String DEFAULT_BASE_URL = "https://openlibrary.org";
    // Open Library asks API clients to identify themselves with a descriptive User-Agent.
    private static final String USER_AGENT = "OpenLibTestGradle (https://github.com/haithamcz/OpenLibTestGradle)";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final String baseUrl;

    public OpenLibraryApiClient() {
        this(DEFAULT_BASE_URL);
    }

    public OpenLibraryApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * Returns the first listed author of the work with the given title and first publication year.
     */
    public Optional<String> findFirstAuthor(String title, int firstPublishYear) throws IOException, InterruptedException {
        String query = "title:\"" + title.replace("\"", "\\\"") + "\" AND first_publish_year:" + firstPublishYear;
        URI uri = URI.create(baseUrl + "/search.json"
                + "?q=" + URLEncoder.encode(query, UTF_8)
                + "&fields=" + URLEncoder.encode("title,author_name,first_publish_year", UTF_8)
                + "&limit=1");

        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Open Library search API returned HTTP " + response.statusCode() + " for " + uri);
        }

        JSONArray docs = new JSONObject(response.body()).optJSONArray("docs");
        if (docs == null || docs.isEmpty()) {
            return Optional.empty();
        }
        JSONArray authors = docs.getJSONObject(0).optJSONArray("author_name");
        if (authors == null || authors.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(authors.getString(0).trim());
    }
}
