
package com.artha.service;

import com.artha.entity.Book;
import com.artha.entity.BookExternalIdentifier;
import com.artha.repository.BookExternalIdentifierRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookExternalIdentifierService {

    private final BookExternalIdentifierRepository repository;

    public BookExternalIdentifierService(
            BookExternalIdentifierRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Optional<Book> findBook(
            String source,
            String externalId
    ) {
        String normalizedSource = normalizeSource(source);
        String normalizedExternalId = normalizeExternalId(externalId);

        return repository.findBySourceAndExternalId(
                normalizedSource,
                normalizedExternalId
        ).map(BookExternalIdentifier::getBook);
    }

    @Transactional
    public BookExternalIdentifier registerIdentifier(
            Book book,
            String source,
            String externalId
    ) {
        if (book == null || book.getId() == null) {
            throw new IllegalArgumentException(
                    "A saved Artha book is required."
            );
        }

        String normalizedSource = normalizeSource(source);
        String normalizedExternalId = normalizeExternalId(externalId);

        Optional<BookExternalIdentifier> existing =
                repository.findBySourceAndExternalId(
                        normalizedSource,
                        normalizedExternalId
                );

        if (existing.isPresent()) {

            BookExternalIdentifier identifier = existing.get();

            if (identifier.getBook() == null
                    || !identifier.getBook().getId().equals(book.getId())) {

                throw new IllegalStateException(
                        "This external identifier is already linked "
                                + "to another Artha book."
                );
            }

            return identifier;
        }

        BookExternalIdentifier identifier =
                new BookExternalIdentifier();

        identifier.setBook(book);
        identifier.setSource(normalizedSource);
        identifier.setExternalId(normalizedExternalId);

        return repository.save(identifier);
    }

    @Transactional(readOnly = true)
    public boolean hasIdentifier(
            UUID bookId,
            String source
    ) {
        if (bookId == null) {
            return false;
        }

        String normalizedSource = normalizeSource(source);

        return repository.existsByBookIdAndSource(
                bookId,
                normalizedSource
        );
    }

    private String normalizeSource(String source) {

        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException(
                    "Metadata source is required."
            );
        }

        return source.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeExternalId(String externalId) {

        if (externalId == null || externalId.isBlank()) {
            throw new IllegalArgumentException(
                    "External identifier is required."
            );
        }

        return externalId.trim();
    }
}
