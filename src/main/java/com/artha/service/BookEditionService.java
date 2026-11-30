
package com.artha.service;

import com.artha.entity.BookEdition;
import com.artha.repository.BookEditionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BookEditionService {

    private final BookEditionRepository editionRepository;

    public BookEditionService(BookEditionRepository editionRepository) {
        this.editionRepository = editionRepository;
    }

    public List<BookEdition> getEditionsByBook(UUID bookId) {
        return editionRepository.findByBookId(bookId);
    }

    public Optional<BookEdition> getEditionByIsbn13(String isbn13) {
        return editionRepository.findByIsbn13(isbn13);
    }

    public Optional<BookEdition> getEditionByIsbn10(String isbn10) {
        return editionRepository.findByIsbn10(isbn10);
    }

    public List<BookEdition> getReadableEditions() {
        return editionRepository.findByReadableTrue();
    }

    public List<BookEdition> getReadableEditionsByBook(UUID bookId) {
        return editionRepository.findByBookIdAndReadableTrue(bookId);
    }

    @Transactional
    public BookEdition saveEdition(BookEdition edition) {
        return editionRepository.save(edition);
    }
}

