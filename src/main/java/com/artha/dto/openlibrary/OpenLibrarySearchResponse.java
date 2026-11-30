
package com.artha.dto.openlibrary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenLibrarySearchResponse(

        Integer numFound,

        Integer start,

        List<BookDocument> docs

) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BookDocument(

            String key,

            String title,

            List<String> author_name,

            Integer first_publish_year,

            List<String> isbn,

            List<String> publisher,

            List<String> subject,

            List<String> language,

            Integer cover_i,

            Integer edition_count,

            Integer number_of_pages_median

    ) {
    }
}
