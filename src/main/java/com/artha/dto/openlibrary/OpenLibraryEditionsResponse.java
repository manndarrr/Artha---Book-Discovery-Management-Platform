package com.artha.dto.openlibrary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenLibraryEditionsResponse(
        Integer size,
        List<EditionDocument> entries
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EditionDocument(
            String key,
            String title,
            String subtitle,
            List<String> publishers,
            String publish_date,
            Integer number_of_pages,
            String pagination,
            String physical_format,
            List<String> isbn_10,
            List<String> isbn_13,
            List<LanguageReference> languages,
            List<WorkReference> works,
            List<Integer> covers
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LanguageReference(
            String key
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WorkReference(
            String key
    ) {}
}