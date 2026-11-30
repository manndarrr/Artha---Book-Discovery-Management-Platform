
package com.artha.repository;

import com.artha.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthorRepository extends JpaRepository<Author, UUID> {

Optional<Author> findByNameIgnoreCase(String name);
    List<Author> findByNameContainingIgnoreCase(String name);

    Optional<Author> findByExternalSourceIdAndMetadataSource(
            String externalSourceId,
            String metadataSource
    );

    boolean existsByNameIgnoreCase(String name);
}

