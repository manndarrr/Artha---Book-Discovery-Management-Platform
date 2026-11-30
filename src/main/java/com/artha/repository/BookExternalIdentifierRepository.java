
package com.artha.repository;

import com.artha.entity.BookExternalIdentifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookExternalIdentifierRepository
        extends JpaRepository<BookExternalIdentifier, UUID> {

    Optional<BookExternalIdentifier> findBySourceAndExternalId(
            String source,
            String externalId
    );

    boolean existsBySourceAndExternalId(
            String source,
            String externalId
    );

    boolean existsByBookIdAndSource(
            UUID bookId,
            String source
    );
}
