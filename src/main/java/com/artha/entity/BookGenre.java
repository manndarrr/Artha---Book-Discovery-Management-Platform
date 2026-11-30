
package com.artha.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
    name = "book_genres",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_book_genre",
            columnNames = {"book_id", "genre_id"}
        )
    }
)
@IdClass(BookGenre.BookGenreId.class)
public class BookGenre {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "genre_id", nullable = false)
    private Genre genre;

    public BookGenre() {
    }

    public BookGenre(Book book, Genre genre) {
        this.book = book;
        this.genre = genre;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public static class BookGenreId implements Serializable {

        private UUID book;
        private UUID genre;

        public BookGenreId() {
        }

        public BookGenreId(UUID book, UUID genre) {
            this.book = book;
            this.genre = genre;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) return true;
            if (!(object instanceof BookGenreId that)) return false;
            return Objects.equals(book, that.book)
                    && Objects.equals(genre, that.genre);
        }

        @Override
        public int hashCode() {
            return Objects.hash(book, genre);
        }
    }
}

