
package com.artha.service;

import com.artha.dto.googlebooks.GoogleBooksResponse;
import com.artha.dto.openlibrary.OpenLibraryEditionsResponse;
import com.artha.dto.openlibrary.OpenLibrarySearchResponse;

import com.artha.entity.*;
import com.artha.integration.GoogleBooksMapper;
import com.artha.integration.OpenLibraryMapper;

import com.artha.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookImportService {

    private static final String GOOGLE_BOOKS = "GOOGLE_BOOKS";
    private static final String OPEN_LIBRARY = "OPEN_LIBRARY";
    private static final String OPEN_LIBRARY_EDITION = "OPEN_LIBRARY_EDITION";

    private final GoogleBooksMapper googleBooksMapper;
    private final OpenLibraryMapper openLibraryMapper;

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    private final BookEditionRepository bookEditionRepository;
    private final BookAuthorRepository bookAuthorRepository;
    private final BookGenreRepository bookGenreRepository;

    private final BookExternalIdentifierService identifierService;

    public BookImportService(
            GoogleBooksMapper googleBooksMapper,
            OpenLibraryMapper openLibraryMapper,
            BookRepository bookRepository,
            AuthorRepository authorRepository,
            GenreRepository genreRepository,
            BookEditionRepository bookEditionRepository,
            BookAuthorRepository bookAuthorRepository,
            BookGenreRepository bookGenreRepository,
            BookExternalIdentifierService identifierService
    ) {
        this.googleBooksMapper = googleBooksMapper;
        this.openLibraryMapper = openLibraryMapper;
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
        this.bookEditionRepository = bookEditionRepository;
        this.bookAuthorRepository = bookAuthorRepository;
        this.bookGenreRepository = bookGenreRepository;
        this.identifierService = identifierService;
    }

    // --------------------------------------------------
    // GOOGLE BOOKS WORK / VOLUME IMPORT
    // --------------------------------------------------

    @Transactional
    public Book importBook(GoogleBooksResponse.Volume volume) {

        if (volume == null
                || volume.id() == null
                || volume.id().isBlank()) {
            throw new IllegalArgumentException(
                    "Google Books volume ID is required."
            );
        }

        Optional<Book> existing = findExistingBook(
                GOOGLE_BOOKS,
                volume.id()
        );

        if (existing.isPresent()) {
            return existing.get();
        }

        Book book = googleBooksMapper.toBook(volume);

        book = saveMetadataBook(book);

        identifierService.registerIdentifier(
                book,
                GOOGLE_BOOKS,
                volume.id()
        );

        BookEdition edition = googleBooksMapper.toEdition(
                volume,
                book
        );

        importEdition(book, edition);

        if (volume.volumeInfo() != null) {

            importAuthors(
                    book,
                    volume.volumeInfo().authors()
            );

            importGenres(
                    book,
                    volume.volumeInfo().categories()
            );
        }

        return book;
    }

    // --------------------------------------------------
    // OPEN LIBRARY WORK IMPORT
    // --------------------------------------------------

    @Transactional
    public Book importOpenLibraryBook(
            OpenLibrarySearchResponse.BookDocument document
    ) {

        if (document == null
                || document.key() == null
                || document.key().isBlank()) {
            throw new IllegalArgumentException(
                    "Open Library work identifier is required."
            );
        }

        Optional<Book> existing = findExistingBook(
                OPEN_LIBRARY,
                document.key()
        );

        if (existing.isPresent()) {
            return existing.get();
        }

        Book book = openLibraryMapper.toBook(document);

        book = saveMetadataBook(book);

        identifierService.registerIdentifier(
                book,
                OPEN_LIBRARY,
                document.key()
        );

        // Work-level ISBNs are intentionally NOT imported.
        // Individual edition records are imported separately.

        importAuthors(
                book,
                document.author_name()
        );

        // Open Library subjects are not automatically imported as genres.
        // Classification will be handled separately.

        return book;
    }

    // --------------------------------------------------
    // OPEN LIBRARY INDIVIDUAL EDITION IMPORT
    // --------------------------------------------------

    @Transactional
    public int importOpenLibraryEditions(
            Book book,
            String workId,
            OpenLibraryEditionsResponse response
    ) {

        if (book == null || book.getId() == null) {
            throw new IllegalArgumentException(
                    "A saved Artha book is required."
            );
        }

        if (workId == null || workId.isBlank()) {
            throw new IllegalArgumentException(
                    "Open Library work ID is required."
            );
        }

        if (response == null || response.entries() == null) {
            throw new IllegalArgumentException(
                    "Open Library edition response is empty."
            );
        }

        String normalizedWorkId = workId.trim();

        if (normalizedWorkId.startsWith("/works/")) {
            normalizedWorkId =
                    normalizedWorkId.substring("/works/".length());
        }

        if (!normalizedWorkId.matches("OL\\d+W")) {
            throw new IllegalArgumentException(
                    "Invalid Open Library work ID."
            );
        }

        String workExternalId = "/works/" + normalizedWorkId;

        Optional<Book> registeredWork =
                identifierService.findBook(
                        OPEN_LIBRARY,
                        workExternalId
                );

        if (registeredWork.isEmpty()
                || !registeredWork.get().getId().equals(book.getId())) {
            throw new IllegalStateException(
                    "The supplied Open Library work is not registered "
                            + "to this Artha book."
            );
        }

        int importedCount = 0;

        for (OpenLibraryEditionsResponse.EditionDocument document
                : response.entries()) {

            if (document == null) {
                continue;
            }

            // If the edition includes work references, verify
            // that it belongs to the requested work.
            if (document.works() != null
                    && !document.works().isEmpty()) {

                boolean belongsToWork = document.works()
                        .stream()
                        .filter(reference ->
                                reference != null
                                        && reference.key() != null)
                        .anyMatch(reference ->
                                reference.key().equals(workExternalId));

                if (!belongsToWork) {
                    throw new IllegalStateException(
                            "Open Library edition "
                                    + document.key()
                                    + " does not belong to work "
                                    + workExternalId
                    );
                }
            }

            if (document.key() == null
                    || document.key().isBlank()) {
                continue;
            }

            // An edition ID must not be linked to another book.
            Optional<Book> existingEdition =
                    identifierService.findBook(
                            OPEN_LIBRARY_EDITION,
                            document.key()
                    );

            if (existingEdition.isPresent()) {

                if (!existingEdition.get().getId().equals(book.getId())) {
                    throw new IllegalStateException(
                            "Open Library edition is already linked "
                                    + "to another Artha book: "
                                    + document.key()
                    );
                }

                // Already imported. Keep the operation idempotent.
                continue;
            }

        BookEdition edition = openLibraryMapper.toEdition(
                document,
                book
        );
        
        edition.setMetadataSource(OPEN_LIBRARY);
        edition.setExternalSourceId(document.key());
        
        validateEditionIdentifiers(book, edition);
        
        bookEditionRepository.save(edition);
        
        identifierService.registerIdentifier(
                book,
                OPEN_LIBRARY_EDITION,
                document.key()
        );

            importedCount++;
        }

        return importedCount;
    }

    // --------------------------------------------------
    // EXTERNAL IDENTIFIER LOOKUP
    // --------------------------------------------------

    private Optional<Book> findExistingBook(
            String source,
            String externalId
    ) {

        Optional<Book> existing = identifierService.findBook(
                source,
                externalId
        );

        if (existing.isPresent()) {
            return existing;
        }

        // Backward compatibility with older imported records.
        Optional<Book> legacyBook =
                bookRepository.findByExternalSourceIdAndMetadataSource(
                        externalId,
                        source
                );

        legacyBook.ifPresent(book ->
                identifierService.registerIdentifier(
                        book,
                        source,
                        externalId
                )
        );

        return legacyBook;
    }

    // --------------------------------------------------
    // BOOK PERSISTENCE
    // --------------------------------------------------

    private Book saveMetadataBook(Book book) {

        if (book == null) {
            throw new IllegalArgumentException(
                    "Book metadata cannot be null."
            );
        }

        book.setAvailable(false);

        return bookRepository.save(book);
    }

    // --------------------------------------------------
    // EDITION IDENTIFIER VALIDATION
    // --------------------------------------------------

    private void validateEditionIdentifiers(
            Book book,
            BookEdition edition
    ) {

        if (edition == null) {
            throw new IllegalArgumentException(
                    "Edition cannot be null."
            );
        }

        if (edition.getIsbn10() == null
                && edition.getIsbn13() == null) {
            return;
        }

        Optional<BookEdition> isbn10Match = Optional.empty();
        Optional<BookEdition> isbn13Match = Optional.empty();

        if (edition.getIsbn10() != null) {
            isbn10Match = bookEditionRepository.findByIsbn10(
                    edition.getIsbn10()
            );
        }

        if (edition.getIsbn13() != null) {
            isbn13Match = bookEditionRepository.findByIsbn13(
                    edition.getIsbn13()
            );
        }

        validateExistingIsbn(book, isbn10Match, "ISBN-10");
        validateExistingIsbn(book, isbn13Match, "ISBN-13");

        if (isbn10Match.isPresent()
                && isbn13Match.isPresent()
                && !isbn10Match.get().getId().equals(
                        isbn13Match.get().getId()
                )) {
            throw new IllegalStateException(
                    "ISBN-10 and ISBN-13 identify different "
                            + "existing editions. Manual reconciliation "
                            + "is required."
            );
        }
    }

    private void validateExistingIsbn(
            Book book,
            Optional<BookEdition> match,
            String identifierType
    ) {

        if (match.isEmpty()) {
            return;
        }

        Book existingBook = match.get().getBook();

        if (existingBook == null
                || !existingBook.getId().equals(book.getId())) {

            throw new IllegalStateException(
                    identifierType
                            + " is already associated with another "
                            + "Artha book. Manual reconciliation "
                            + "is required."
            );
        }

        throw new IllegalStateException(
                identifierType
                        + " already exists for this book. "
                        + "The edition requires reconciliation "
                        + "rather than duplicate insertion."
        );
    }

    // --------------------------------------------------
    // GOOGLE BOOKS EDITION IMPORT
    // --------------------------------------------------

    private void importEdition(
            Book book,
            BookEdition edition
    ) {

        if (edition == null) {
            return;
        }

        edition.setBook(book);

        validateEditionIdentifiers(book, edition);

        bookEditionRepository.save(edition);
    }

    // --------------------------------------------------
    // AUTHOR IMPORT
    // --------------------------------------------------

    private void importAuthors(
            Book book,
            List<String> authorNames
    ) {

        if (authorNames == null || authorNames.isEmpty()) {
            return;
        }

        int displayOrder = 0;

        for (String authorName : authorNames) {

            if (authorName == null || authorName.isBlank()) {
                continue;
            }

            String normalizedName = authorName.trim();

            Author author = authorRepository
                    .findByNameIgnoreCase(normalizedName)
                    .orElseGet(() -> {

                        Author newAuthor = new Author();
                        newAuthor.setName(normalizedName);

                        return authorRepository.save(newAuthor);
                    });

            boolean alreadyLinked = bookAuthorRepository
                    .findByBookId(book.getId())
                    .stream()
                    .anyMatch(link ->
                            link.getAuthor().getId()
                                    .equals(author.getId())
                    );

            if (!alreadyLinked) {

                BookAuthor relationship = new BookAuthor();

                relationship.setBook(book);
                relationship.setAuthor(author);
                relationship.setDisplayOrder(displayOrder);
                relationship.setContributionRole("AUTHOR");

                bookAuthorRepository.save(relationship);
            }

            displayOrder++;
        }
    }

    // --------------------------------------------------
    // GENRE IMPORT
    // --------------------------------------------------

    private void importGenres(
            Book book,
            List<String> genreNames
    ) {

        if (genreNames == null || genreNames.isEmpty()) {
            return;
        }

        for (String genreName : genreNames) {

            if (genreName == null || genreName.isBlank()) {
                continue;
            }

            String normalizedName = genreName.trim();

            Genre genre = genreRepository
                    .findByNameIgnoreCase(normalizedName)
                    .orElseGet(() -> {

                        Genre newGenre = new Genre();
                        newGenre.setName(normalizedName);

                        return genreRepository.save(newGenre);
                    });

            boolean alreadyLinked = bookGenreRepository
                    .findByBookId(book.getId())
                    .stream()
                    .anyMatch(link ->
                            link.getGenre().getId()
                                    .equals(genre.getId())
                    );

            if (!alreadyLinked) {

                BookGenre relationship = new BookGenre();

                relationship.setBook(book);
                relationship.setGenre(genre);

                bookGenreRepository.save(relationship);
            }
        }
    }
}
