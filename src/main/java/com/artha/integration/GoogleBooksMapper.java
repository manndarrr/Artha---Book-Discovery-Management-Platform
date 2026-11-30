
package com.artha.integration;

import com.artha.entity.BookEdition;
import java.util.List;
import com.artha.dto.googlebooks.GoogleBooksResponse;
import com.artha.entity.Book;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
public class GoogleBooksMapper {


public BookEdition toEdition(
        GoogleBooksResponse.Volume volume,
        Book book
) {
    if (volume == null || volume.volumeInfo() == null || book == null) {
        throw new IllegalArgumentException(
                "Volume information and book are required."
        );
    }

    GoogleBooksResponse.VolumeInfo info = volume.volumeInfo();

    BookEdition edition = new BookEdition();
    edition.setBook(book);
    edition.setFormat("UNKNOWN");
    edition.setReadable(false);

    edition.setPublisher(info.publisher());
    edition.setPageCount(info.pageCount());

    List<GoogleBooksResponse.IndustryIdentifier> identifiers =
            info.industryIdentifiers();

    if (identifiers != null) {
        for (GoogleBooksResponse.IndustryIdentifier identifier : identifiers) {
            if (identifier == null || identifier.identifier() == null) {
                continue;
            }

            switch (identifier.type()) {
                case "ISBN_10" -> edition.setIsbn10(identifier.identifier());
                case "ISBN_13" -> edition.setIsbn13(identifier.identifier());
            }
        }
    }

    return edition;
}

    public Book toBook(GoogleBooksResponse.Volume volume) {

        if (volume == null || volume.volumeInfo() == null) {
            throw new IllegalArgumentException(
                    "Google Books volume information cannot be empty."
            );
        }

        GoogleBooksResponse.VolumeInfo info = volume.volumeInfo();

        Book book = new Book();

        book.setTitle(info.title());
        book.setSubtitle(info.subtitle());
        book.setDescription(info.description());
        book.setLanguage(info.language());
        book.setMetadataSource("GOOGLE_BOOKS");
        book.setExternalSourceId(volume.id());

        if (info.imageLinks() != null) {
            String coverUrl = info.imageLinks().thumbnail();

            if (coverUrl == null || coverUrl.isBlank()) {
                coverUrl = info.imageLinks().smallThumbnail();
            }

            if (coverUrl != null && !coverUrl.isBlank()) {
                book.setCoverImageUrl(
                        coverUrl.replace("http://", "https://")
                );
            }
        }

        book.setOriginalPublicationDate(
                parsePublicationDate(info.publishedDate())
        );

        return book;
    }

    private LocalDate parsePublicationDate(String publishedDate) {

        if (publishedDate == null || publishedDate.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(publishedDate);
        } catch (DateTimeParseException ignored) {
            // Google Books may return only a year or year-month.
        }

        try {
            return LocalDate.parse(publishedDate + "-01-01");
        } catch (DateTimeParseException ignored) {
            // Try year-month format.
        }

        try {
            return LocalDate.parse(publishedDate + "-01");
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }
}

