
package com.artha.integration;

import com.artha.dto.openlibrary.OpenLibraryEditionsResponse;
import com.artha.dto.openlibrary.OpenLibrarySearchResponse;
import com.artha.entity.Book;
import com.artha.entity.BookEdition;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.YearMonth;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class OpenLibraryMapper {

    private static final String COVER_BASE_URL =
            "https://covers.openlibrary.org/b/id/";

    public Book toBook(
            OpenLibrarySearchResponse.BookDocument document
    ) {
        validateWorkDocument(document);

        Book book = new Book();

        book.setTitle(document.title().trim());
        book.setExternalSourceId(document.key());
        book.setMetadataSource("OPEN_LIBRARY");
        book.setAvailable(false);

        if (document.language() != null
                && !document.language().isEmpty()) {
            book.setLanguage(document.language().get(0));
        }

        if (document.first_publish_year() != null
                && document.first_publish_year() > 0) {
            book.setOriginalPublicationDate(
                    LocalDate.of(
                            document.first_publish_year(),
                            1,
                            1
                    )
            );
        }

        if (document.cover_i() != null
                && document.cover_i() > 0) {
            book.setCoverImageUrl(
                    COVER_BASE_URL
                            + document.cover_i()
                            + "-L.jpg"
            );
        }

        return book;
    }

    public BookEdition toEdition(
            OpenLibraryEditionsResponse.EditionDocument document,
            Book book
    ) {
        validateEditionDocument(document);

        if (book == null) {
            throw new IllegalArgumentException(
                    "Book is required to create an edition."
            );
        }

        BookEdition edition = new BookEdition();

        edition.setBook(book);
        edition.setReadable(false);

        edition.setEditionTitle(document.title().trim());
        edition.setSubtitle(normalizeOptional(document.subtitle()));

        edition.setMetadataSource("OPEN_LIBRARY");
        edition.setExternalSourceId(document.key());

        edition.setLanguage(extractLanguage(document.languages()));

        edition.setCoverImageUrl(
                extractCoverUrl(document.covers())
        );

        edition.setFormat(
                normalizeOptional(document.physical_format()) == null
                        ? "UNKNOWN"
                        : document.physical_format().trim()
        );

        if (document.publishers() != null
                && !document.publishers().isEmpty()) {
            edition.setPublisher(
                    normalizeOptional(document.publishers().get(0))
            );
        }

        edition.setPublicationDate(
                parsePublicationDate(document.publish_date())
        );

        Integer pageCount = document.number_of_pages();

        if (pageCount == null || pageCount <= 0) {
            pageCount = parsePageCount(document.pagination());
        }

        if (pageCount != null && pageCount > 0) {
            edition.setPageCount(pageCount);
        }

        edition.setIsbn10(
                extractIsbn(document.isbn_10(), 10)
        );

        edition.setIsbn13(
                extractIsbn(document.isbn_13(), 13)
        );

        return edition;
    }

    private String extractLanguage(
            List<OpenLibraryEditionsResponse.LanguageReference> languages
    ) {
        if (languages == null || languages.isEmpty()) {
            return null;
        }

        for (OpenLibraryEditionsResponse.LanguageReference language : languages) {
            if (language == null || language.key() == null) {
                continue;
            }

            String key = language.key().trim();

            if (key.matches("/languages/[a-z]{3}")) {
                return key.substring("/languages/".length());
            }
        }

        return null;
    }

    private String extractCoverUrl(List<Integer> covers) {
        if (covers == null || covers.isEmpty()) {
            return null;
        }

        for (Integer coverId : covers) {
            if (coverId != null && coverId > 0) {
                return COVER_BASE_URL + coverId + "-L.jpg";
            }
        }

        return null;
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String extractIsbn(
            List<String> identifiers,
            int expectedLength
    ) {
        if (identifiers == null || identifiers.isEmpty()) {
            return null;
        }

        for (String identifier : identifiers) {
            if (identifier == null || identifier.isBlank()) {
                continue;
            }

            String normalized = identifier
                    .replaceAll("[^0-9Xx]", "")
                    .toUpperCase(Locale.ROOT);

            if (normalized.length() == expectedLength) {
                return normalized;
            }
        }

        return null;
    }

    private Integer parsePageCount(String pagination) {
        if (pagination == null || pagination.isBlank()) {
            return null;
        }

        Matcher matcher = Pattern
                .compile("(\\d+)\\s*(?:pages?)?\\s*$",
                        Pattern.CASE_INSENSITIVE)
                .matcher(pagination.trim());

        if (!matcher.find()) {
            return null;
        }

        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private LocalDate parsePublicationDate(String publishDate) {
        if (publishDate == null || publishDate.isBlank()) {
            return null;
        }

        String value = publishDate.trim();

        if (value.matches("\\d{4}")) {
            return LocalDate.of(
                    Integer.parseInt(value),
                    1,
                    1
            );
        }

        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {
            // Try other supported formats.
        }

        try {
            return YearMonth.parse(
                    value,
                    DateTimeFormatter.ofPattern(
                            "MMMM uuuu",
                            Locale.ENGLISH
                    )
            ).atDay(1);
        } catch (DateTimeParseException ignored) {
            // Try the next format.
        }

        try {
            return LocalDate.parse(
                    value,
                    DateTimeFormatter.ofPattern(
                            "d MMMM uuuu",
                            Locale.ENGLISH
                    )
            );
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }

    private void validateWorkDocument(
            OpenLibrarySearchResponse.BookDocument document
    ) {
        if (document == null) {
            throw new IllegalArgumentException(
                    "Open Library work document cannot be null."
            );
        }

        if (document.key() == null
                || !document.key().matches("/works/OL\\d+W")) {
            throw new IllegalArgumentException(
                    "A valid Open Library work identifier is required."
            );
        }

        if (document.title() == null
                || document.title().isBlank()) {
            throw new IllegalArgumentException(
                    "Book title is required."
            );
        }
    }

    private void validateEditionDocument(
            OpenLibraryEditionsResponse.EditionDocument document
    ) {
        if (document == null) {
            throw new IllegalArgumentException(
                    "Open Library edition document cannot be null."
            );
        }

        if (document.key() == null
                || !document.key().matches("/books/OL\\d+M")) {
            throw new IllegalArgumentException(
                    "A valid Open Library edition identifier is required."
            );
        }

        if (document.title() == null
                || document.title().isBlank()) {
            throw new IllegalArgumentException(
                    "Edition title is required."
            );
        }
    }
}
