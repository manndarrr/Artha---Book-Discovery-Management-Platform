
package com.artha.integration;

import com.artha.dto.googlebooks.GoogleBooksResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GoogleBooksClient {

    private static final String API_BASE_URL =
            "https://www.googleapis.com/books/v1";

    private final RestClient restClient;
    private final String apiKey;

    public GoogleBooksClient(
            RestClient.Builder restClientBuilder,
            @Value("${google.books.api-key:}") String apiKey
    ) {
        this.restClient = restClientBuilder.build();
        this.apiKey = apiKey;
    }

    public GoogleBooksResponse searchBooks(
            String query,
            int startIndex,
            int maxResults
    ) {

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Book search query cannot be empty."
            );
        }

        if (startIndex < 0) {
            throw new IllegalArgumentException(
                    "Start index cannot be negative."
            );
        }

        if (maxResults < 1 || maxResults > 40) {
            throw new IllegalArgumentException(
                    "Maximum results must be between 1 and 40."
            );
        }

        UriComponentsBuilder uriBuilder = UriComponentsBuilder
                .fromUriString(API_BASE_URL + "/volumes")
                .queryParam("q", query)
                .queryParam("startIndex", startIndex)
                .queryParam("maxResults", maxResults)
                .queryParam("printType", "books")
                .queryParam("projection", "full");

        if (apiKey != null && !apiKey.isBlank()) {
            uriBuilder.queryParam("key", apiKey);
        }

        return restClient.get()
                .uri(uriBuilder.build().encode().toUri())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new IllegalStateException(
                            "Google Books API request failed with HTTP "
                                    + response.getStatusCode()
                    );
                })
                .body(GoogleBooksResponse.class);
    }
}
