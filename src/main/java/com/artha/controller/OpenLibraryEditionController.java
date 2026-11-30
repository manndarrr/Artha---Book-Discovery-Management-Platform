package com.artha.controller;

import com.artha.dto.openlibrary.OpenLibraryEditionsResponse;
import com.artha.dto.openlibrary.OpenLibraryWorkDetailsResponse;
import com.artha.dto.openlibrary.OpenLibraryWorkResponse;
import com.artha.integration.OpenLibraryClient;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/open-library/works")
public class OpenLibraryEditionController {

    private final OpenLibraryClient openLibraryClient;

    public OpenLibraryEditionController(
            OpenLibraryClient openLibraryClient
    ) {
        this.openLibraryClient = openLibraryClient;
    }

    @GetMapping("/{workId}/editions")
    public ResponseEntity<OpenLibraryEditionsResponse> getWorkEditions(
            @PathVariable String workId,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        OpenLibraryEditionsResponse response =
                openLibraryClient.getWorkEditions(workId, limit, offset);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{workId}/details")
    public ResponseEntity<OpenLibraryWorkDetailsResponse> getWorkDetails(
            @PathVariable String workId,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        OpenLibraryWorkResponse work =
                openLibraryClient.getWork(workId);

        OpenLibraryEditionsResponse editions =
                openLibraryClient.getWorkEditions(
                        workId,
                        limit,
                        offset
                );

        OpenLibraryWorkDetailsResponse response =
                new OpenLibraryWorkDetailsResponse(work, editions);

        return ResponseEntity.ok(response);
    }
}