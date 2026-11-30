package com.artha.repository;

import com.artha.entity.BookAuthor;
import com.artha.entity.BookAuthor.BookAuthorId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookAuthorRepository
        extends JpaRepository<BookAuthor, BookAuthorId> {

    List<BookAuthor> findByBookId(java.util.UUID bookId);

    List<BookAuthor> findByAuthorId(java.util.UUID authorId);
}
