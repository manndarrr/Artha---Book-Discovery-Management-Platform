
package com.artha.dto.googlebooks;

import java.util.List;

public record GoogleBooksResponse(
        Integer totalItems,
        List<Volume> items
) {

    public record Volume(
            String id,
            VolumeInfo volumeInfo
    ) {
    }

    public record VolumeInfo(
            String title,
            String subtitle,
            List<String> authors,
            String publisher,
            String publishedDate,
            String description,
            List<IndustryIdentifier> industryIdentifiers,
            Integer pageCount,
            String language,
            List<String> categories,
            ImageLinks imageLinks
    ) {
    }

    public record IndustryIdentifier(
            String type,
            String identifier
    ) {
    }

    public record ImageLinks(
            String smallThumbnail,
            String thumbnail
    ) {
    }
}

