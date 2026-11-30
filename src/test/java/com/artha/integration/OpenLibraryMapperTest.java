
package com.artha.integration;

import com.artha.dto.openlibrary.OpenLibraryEditionsResponse;
import com.artha.entity.Book;
import com.artha.entity.BookEdition;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenLibraryMapperTest {

    private final OpenLibraryMapper mapper = new OpenLibraryMapper();

    @Test
    void mapperShouldBeInitializable() {
        assertNotNull(mapper);
    }

    @Test
    void shouldMapYearOnlyPublicationDate() {
        var document = createEdition("2020", 431, null);
        BookEdition edition = mapper.toEdition(document, new Book());
        assertEquals(LocalDate.of(2020, 1, 1), edition.getPublicationDate());
    }

    @Test
    void shouldMapFullPublicationDate() {
        var document = createEdition("2020-03-15", 300, null);
        BookEdition edition = mapper.toEdition(document, new Book());
        assertEquals(LocalDate.of(2020, 3, 15), edition.getPublicationDate());
    }

    @Test
    void shouldMapMonthAndYearPublicationDate() {
        var document = createEdition("March 2020", 300, null);
        BookEdition edition = mapper.toEdition(document, new Book());
        assertEquals(LocalDate.of(2020, 3, 1), edition.getPublicationDate());
    }

    @Test
    void shouldReturnNullForInvalidPublicationDate() {
        var document = createEdition("Unknown date", 300, null);
        BookEdition edition = mapper.toEdition(document, new Book());
        assertNull(edition.getPublicationDate());
    }

    @Test
    void shouldMapPageCountFromNumberOfPages() {
        var document = createEdition("2020", 431, null);
        BookEdition edition = mapper.toEdition(document, new Book());
        assertEquals(431, edition.getPageCount());
    }

    @Test
    void shouldMapPageCountFromPaginationWhenNumberOfPagesIsMissing() {
        var document = createEdition("2020", null, "210");
        BookEdition edition = mapper.toEdition(document, new Book());
        assertEquals(210, edition.getPageCount());
    }

    private OpenLibraryEditionsResponse.EditionDocument createEdition(
            String publishDate,
            Integer numberOfPages,
            String pagination
    ) {
        return new OpenLibraryEditionsResponse.EditionDocument(
                "/books/OL48590937M",
                "The Great Gatsby",
                null,
                List.of("Anaconda"),
                publishDate,
                numberOfPages,
                pagination,
                "Paperback",
                null,
                List.of("9783730600009"),
                null,
                null,
                null
        );
    }
}
