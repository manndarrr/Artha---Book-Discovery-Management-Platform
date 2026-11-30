
package com.artha.integration;

import com.artha.dto.openlibrary.OpenLibraryEditionsResponse;
import com.artha.dto.openlibrary.OpenLibrarySearchResponse;
import com.artha.dto.openlibrary.OpenLibraryWorkResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class OpenLibraryClient {

    private static final String API_BASE_URL = "https://openlibrary.org";

    private final RestClient restClient;

    public OpenLibraryClient(
            RestClient.Builder restClientBuilder,
            @Value("${ARTHA_CONTACT_EMAIL:}") String contactEmail
    ) {
        if (contactEmail == null || contactEmail.isBlank()) {
            throw new IllegalStateException(
                    "ARTHA_CONTACT_EMAIL must be configured."
            );
        }

        this.restClient = restClientBuilder
                .baseUrl(API_BASE_URL)
                .defaultHeader(
                        "User-Agent",
                        "ArthaBookDiscovery/1.0 (contact: " + contactEmail + ")"
                )
                .build();
    }

    // --------------------------------------------------
    // SEARCH WORKS
    // --------------------------------------------------

    public OpenLibrarySearchResponse searchBooks(
            String query,
            int page,
            int limit
    ) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Book search query cannot be empty."
            );
        }

        if (page < 1) {
            throw new IllegalArgumentException(
                    "Page must start from 1."
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 100."
            );
        }

        var uri = UriComponentsBuilder
                .fromPath("/search.json")
                .queryParam("q", query)
                .queryParam("page", page)
                .queryParam("limit", limit)
                .queryParam(
                        "fields",
                        "key,title,author_name,first_publish_year,isbn,publisher,subject,language,cover_i,edition_count,number_of_pages_median"
                )
                .build()
                .encode()
                .toUri();

        return restClient.get()
                .uri(uri)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        (request, response) -> {
                            throw new IllegalStateException(
                                    "Open Library search request failed with HTTP "
                                            + response.getStatusCode()
                            );
                        }
                )
                .body(OpenLibrarySearchResponse.class);
    }

    // --------------------------------------------------
    // GET A SPECIFIC WORK
    // --------------------------------------------------

    public OpenLibraryWorkResponse getWork(String workId) {

        if (workId == null || !workId.matches("OL\\d+W")) {
            throw new IllegalArgumentException(
                    "A valid Open Library work ID is required."
            );
        }

        var uri = UriComponentsBuilder
                .fromPath("/works/{workId}.json")
                .buildAndExpand(workId)
                .encode()
                .toUri();

        return restClient.get()
                .uri(uri)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        (request, response) -> {
                            throw new IllegalStateException(
                                    "Open Library work request failed with HTTP "
                                            + response.getStatusCode()
                            );
                        }
                )
                .body(OpenLibraryWorkResponse.class);
    }

    // --------------------------------------------------
    // GET INDIVIDUAL EDITIONS
    // --------------------------------------------------

    public OpenLibraryEditionsResponse getWorkEditions(
            String workId,
            int limit,
            int offset
    ) {
        if (workId == null || !workId.matches("OL\\d+W")) {
            throw new IllegalArgumentException(
                    "A valid Open Library work ID is required."
            );
        }

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Limit must be between 1 and 100."
            );
        }

        if (offset < 0) {
            throw new IllegalArgumentException(
                    "Offset cannot be negative."
            );
        }

        var uri = UriComponentsBuilder
                .fromPath("/works/{workId}/editions.json")
                .queryParam("limit", limit)
                .queryParam("offset", offset)
                .buildAndExpand(workId)
                .encode()
                .toUri();

        return restClient.get()
                .uri(uri)
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        (request, response) -> {
                            throw new IllegalStateException(
                                    "Open Library editions request failed with HTTP "
                                            + response.getStatusCode()
                            );
                        }
                )
                .body(OpenLibraryEditionsResponse.class);
    }
}
