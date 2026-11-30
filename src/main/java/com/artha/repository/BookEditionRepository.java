
package com.artha.repository;

import com.artha.entity.BookEdition;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookEditionRepository
        extends JpaRepository<BookEdition, UUID> {

    List<BookEdition> findByBookId(UUID bookId);

    Optional<BookEdition> findByIsbn13(String isbn13);

    Optional<BookEdition> findByIsbn10(String isbn10);

    List<BookEdition> findByReadableTrue();

    List<BookEdition> findByBookIdAndReadableTrue(UUID bookId);

    boolean existsByBookIdAndIsbn13(UUID bookId, String isbn13);

    boolean existsByBookIdAndIsbn10(UUID bookId, String isbn10);
}
