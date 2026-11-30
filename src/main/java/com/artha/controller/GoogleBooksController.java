
package com.artha.controller;

import com.artha.dto.googlebooks.GoogleBooksResponse;
import com.artha.integration.GoogleBooksClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/google-books")
public class GoogleBooksController {

    private final GoogleBooksClient googleBooksClient;

    public GoogleBooksController(
            GoogleBooksClient googleBooksClient
    ) {
        this.googleBooksClient = googleBooksClient;
    }

    @GetMapping("/search")
    public ResponseEntity<GoogleBooksResponse> searchBooks(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        if (query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty."
            );
        }

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page cannot be negative."
            );
        }

        if (size < 1 || size > 40) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 40."
            );
        }

        int startIndex = Math.multiplyExact(page, size);

        GoogleBooksResponse response =
                googleBooksClient.searchBooks(
                        query,
                        startIndex,
                        size
                );

        return ResponseEntity.ok(response);
    }
}
