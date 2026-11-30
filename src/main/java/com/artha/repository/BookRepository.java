
package com.artha.repository;

import com.artha.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, UUID> {

    List<Book> findByAvailableTrue();

    List<Book> findByFeaturedTrueAndAvailableTrue();

    Optional<Book> findByExternalSourceIdAndMetadataSource(
            String externalSourceId,
            String metadataSource
    );

    boolean existsByTitleIgnoreCase(String title);
}

