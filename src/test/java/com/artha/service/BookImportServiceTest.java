
package com.artha.service;

import com.artha.dto.openlibrary.OpenLibraryEditionsResponse;
import com.artha.dto.openlibrary.OpenLibrarySearchResponse;
import com.artha.entity.Book;
import com.artha.entity.BookEdition;
import com.artha.integration.GoogleBooksMapper;
import com.artha.integration.OpenLibraryMapper;
import com.artha.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookImportServiceTest {

    private BookImportService bookImportService;
    private BookRepository bookRepository;
    private BookEditionRepository bookEditionRepository;
    private OpenLibraryMapper openLibraryMapper;
    private BookExternalIdentifierService identifierService;

    @BeforeEach
    void setUp() {
        bookRepository = mock(BookRepository.class);
        bookEditionRepository = mock(BookEditionRepository.class);
        openLibraryMapper = mock(OpenLibraryMapper.class);
        identifierService = mock(BookExternalIdentifierService.class);

        bookImportService = new BookImportService(
                mock(GoogleBooksMapper.class),
                openLibraryMapper,
                bookRepository,
                mock(AuthorRepository.class),
                mock(GenreRepository.class),
                bookEditionRepository,
                mock(BookAuthorRepository.class),
                mock(BookGenreRepository.class),
                identifierService
        );
    }

    @Test
    void shouldRejectNullGoogleBooksVolume() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookImportService.importBook(null)
        );

        assertEquals("Google Books volume ID is required.",
                exception.getMessage());
    }

    @Test
    void shouldRejectNullOpenLibraryWork() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookImportService.importOpenLibraryBook(null)
        );

        assertEquals("Open Library work identifier is required.",
                exception.getMessage());
    }

    @Test
    void shouldReturnExistingBookWhenOpenLibraryWorkIsAlreadyImported() {
        String workId = "/works/OL468431W";
        Book existingBook = new Book();

        when(identifierService.findBook("OPEN_LIBRARY", workId))
                .thenReturn(Optional.of(existingBook));

        OpenLibrarySearchResponse.BookDocument document =
                new OpenLibrarySearchResponse.BookDocument(
                        workId, "The Great Gatsby", null, 1925,
                        null, null, null, null, null, null, null
                );

        Book result = bookImportService.importOpenLibraryBook(document);

        assertSame(existingBook, result);
        verify(identifierService).findBook("OPEN_LIBRARY", workId);
        verifyNoInteractions(bookRepository);
    }

    @Test
    void shouldRejectEditionImportForUnsavedBook() {
        Book unsavedBook = new Book();

        OpenLibraryEditionsResponse response =
                new OpenLibraryEditionsResponse(0, List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookImportService.importOpenLibraryEditions(
                        unsavedBook, "OL468431W", response
                )
        );

        assertEquals("A saved Artha book is required.",
                exception.getMessage());
    }

    @Test
    void shouldRejectEditionBelongingToDifferentWork() {
        Book savedBook = mock(Book.class);
        when(savedBook.getId()).thenReturn(UUID.randomUUID());

        String workId = "/works/OL468431W";

        when(identifierService.findBook("OPEN_LIBRARY", workId))
                .thenReturn(Optional.of(savedBook));

        OpenLibraryEditionsResponse.EditionDocument edition =
                new OpenLibraryEditionsResponse.EditionDocument(
                        "/books/OL48590937M",
                        "The Great Gatsby",
                        null, null, "2020", 300, null,
                        "Paperback", null, null, null,
                        List.of(new OpenLibraryEditionsResponse.WorkReference(
                                "/works/OL999999W"
                        )),
                        null
                );

        OpenLibraryEditionsResponse response =
                new OpenLibraryEditionsResponse(1, List.of(edition));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> bookImportService.importOpenLibraryEditions(
                        savedBook, "OL468431W", response
                )
        );

        assertTrue(exception.getMessage().contains("does not belong to work"));
    }

    @Test
    void shouldSkipEditionAlreadyImportedForSameBook() {
        UUID bookId = UUID.randomUUID();
        Book savedBook = mock(Book.class);
        when(savedBook.getId()).thenReturn(bookId);

        String workId = "/works/OL468431W";
        String editionId = "/books/OL48590937M";

        when(identifierService.findBook("OPEN_LIBRARY", workId))
                .thenReturn(Optional.of(savedBook));

        when(identifierService.findBook(
                "OPEN_LIBRARY_EDITION", editionId
        )).thenReturn(Optional.of(savedBook));

        OpenLibraryEditionsResponse.EditionDocument edition =
                new OpenLibraryEditionsResponse.EditionDocument(
                        editionId, "The Great Gatsby",
                        null, null, "2020", 300, null,
                        "Paperback", null, null, null,
                        List.of(new OpenLibraryEditionsResponse.WorkReference(
                                workId
                        )),
                        null
                );

        int importedCount =
                bookImportService.importOpenLibraryEditions(
                        savedBook,
                        "OL468431W",
                        new OpenLibraryEditionsResponse(1, List.of(edition))
                );

        assertEquals(0, importedCount);

        verify(identifierService).findBook(
                "OPEN_LIBRARY_EDITION", editionId
        );
        verifyNoInteractions(openLibraryMapper);
        verifyNoInteractions(bookEditionRepository);
    }

    @Test
    void shouldRejectIsbnAlreadyAssociatedWithAnotherBook() {
        UUID currentBookId = UUID.randomUUID();
        UUID otherBookId = UUID.randomUUID();

        Book currentBook = mock(Book.class);
        Book otherBook = mock(Book.class);

        when(currentBook.getId()).thenReturn(currentBookId);
        when(otherBook.getId()).thenReturn(otherBookId);

        String workId = "/works/OL468431W";
        String editionId = "/books/OL48590937M";
        String isbn13 = "9783730600009";

        when(identifierService.findBook("OPEN_LIBRARY", workId))
                .thenReturn(Optional.of(currentBook));

        when(identifierService.findBook(
                "OPEN_LIBRARY_EDITION", editionId
        )).thenReturn(Optional.empty());

        OpenLibraryEditionsResponse.EditionDocument document =
                new OpenLibraryEditionsResponse.EditionDocument(
                        editionId, "The Great Gatsby",
                        null, null, "2020", 300, null,
                        "Paperback", null, List.of(isbn13),
                        null,
                        List.of(new OpenLibraryEditionsResponse.WorkReference(
                                workId
                        )),
                        null
                );

                BookEdition incomingEdition = new BookEdition();
                incomingEdition.setBook(currentBook);
                incomingEdition.setIsbn13(isbn13);
                
                when(openLibraryMapper.toEdition(document, currentBook))
                        .thenReturn(incomingEdition);

        BookEdition existingEdition = new BookEdition();
        existingEdition.setBook(otherBook);
        existingEdition.setIsbn13(isbn13);

        when(bookEditionRepository.findByIsbn13(isbn13))
                .thenReturn(Optional.of(existingEdition));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> bookImportService.importOpenLibraryEditions(
                        currentBook,
                        "OL468431W",
                        new OpenLibraryEditionsResponse(1, List.of(document))
                )
        );

        assertTrue(exception.getMessage().contains(
                "already associated with another"
        ));

        verify(bookEditionRepository, never()).save(any(BookEdition.class));
    }

    @Test
    void shouldRejectDuplicateIsbnForSameBookAndRequireReconciliation() {
        UUID bookId = UUID.randomUUID();

        Book savedBook = mock(Book.class);
        when(savedBook.getId()).thenReturn(bookId);

        String workId = "/works/OL468431W";
        String editionId = "/books/OL48590937M";
        String isbn13 = "9783730600009";

        when(identifierService.findBook("OPEN_LIBRARY", workId))
                .thenReturn(Optional.of(savedBook));

        when(identifierService.findBook(
                "OPEN_LIBRARY_EDITION", editionId
        )).thenReturn(Optional.empty());

        OpenLibraryEditionsResponse.EditionDocument document =
                new OpenLibraryEditionsResponse.EditionDocument(
                        editionId, "The Great Gatsby",
                        null, null, "2020", 300, null,
                        "Paperback", null, List.of(isbn13),
                        null,
                        List.of(new OpenLibraryEditionsResponse.WorkReference(
                                workId
                        )),
                        null
                );

        BookEdition incomingEdition = new BookEdition();
        incomingEdition.setIsbn13(isbn13);

        when(openLibraryMapper.toEdition(document, savedBook))
                .thenReturn(incomingEdition);

        BookEdition existingEdition = new BookEdition();
        existingEdition.setBook(savedBook);
        existingEdition.setIsbn13(isbn13);

        when(bookEditionRepository.findByIsbn13(isbn13))
                .thenReturn(Optional.of(existingEdition));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> bookImportService.importOpenLibraryEditions(
                        savedBook,
                        "OL468431W",
                        new OpenLibraryEditionsResponse(1, List.of(document))
                )
        );

        assertTrue(exception.getMessage().contains(
                "already exists for this book"
        ));

        verify(bookEditionRepository, never()).save(any(BookEdition.class));
    }

    @Test
    void shouldSuccessfullyImportNewEdition() {
        UUID bookId = UUID.randomUUID();

        Book savedBook = mock(Book.class);
        when(savedBook.getId()).thenReturn(bookId);

        String workId = "/works/OL468431W";
        String editionId = "/books/OL48590937M";
        String isbn13 = "9783730600009";

        when(identifierService.findBook("OPEN_LIBRARY", workId))
                .thenReturn(Optional.of(savedBook));

        when(identifierService.findBook(
                "OPEN_LIBRARY_EDITION", editionId
        )).thenReturn(Optional.empty());

        OpenLibraryEditionsResponse.EditionDocument document =
                new OpenLibraryEditionsResponse.EditionDocument(
                        editionId, "The Great Gatsby",
                        null, null, "2020", 300, null,
                        "Paperback", null, List.of(isbn13),
                        null,
                        List.of(new OpenLibraryEditionsResponse.WorkReference(
                                workId
                        )),
                        null
                );

                BookEdition incomingEdition = new BookEdition();
                incomingEdition.setBook(savedBook);
                incomingEdition.setIsbn13(isbn13);
                
                when(openLibraryMapper.toEdition(document, savedBook))
                        .thenReturn(incomingEdition);

        when(bookEditionRepository.findByIsbn13(isbn13))
                .thenReturn(Optional.empty());

        OpenLibraryEditionsResponse response =
                new OpenLibraryEditionsResponse(1, List.of(document));

        int importedCount =
                bookImportService.importOpenLibraryEditions(
                        savedBook, "OL468431W", response
                );

        assertEquals(1, importedCount);

        verify(bookEditionRepository).save(incomingEdition);

        verify(identifierService).registerIdentifier(
                savedBook,
                "OPEN_LIBRARY_EDITION",
                editionId
        );

        assertSame(savedBook, incomingEdition.getBook());
    }
}
