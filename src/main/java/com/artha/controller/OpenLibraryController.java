
package com.artha.controller;

import com.artha.dto.openlibrary.OpenLibrarySearchResponse;
import com.artha.dto.openlibrary.OpenLibraryWorkResponse;
import com.artha.integration.OpenLibraryClient;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/open-library")
public class OpenLibraryController {

    private final OpenLibraryClient openLibraryClient;

    public OpenLibraryController(
            OpenLibraryClient openLibraryClient
    ) {
        this.openLibraryClient = openLibraryClient;
    }

    @GetMapping("/search")
    public ResponseEntity<OpenLibrarySearchResponse> searchBooks(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty."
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

        OpenLibrarySearchResponse response =
                openLibraryClient.searchBooks(query, page, limit);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/works/{workId}")
    public ResponseEntity<OpenLibraryWorkResponse> getWork(
            @PathVariable String workId
    ) {
        OpenLibraryWorkResponse response =
                openLibraryClient.getWork(workId);

        return ResponseEntity.ok(response);
    }
}
