package com.artha.repository;

import com.artha.entity.BookGenre;
import com.artha.entity.BookGenre.BookGenreId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BookGenreRepository
        extends JpaRepository<BookGenre, BookGenreId> {

    List<BookGenre> findByBookId(UUID bookId);

    List<BookGenre> findByGenreId(UUID genreId);
}
