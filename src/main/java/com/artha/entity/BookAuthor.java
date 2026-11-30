
package com.artha.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
    name = "book_authors",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_book_author",
            columnNames = {"book_id", "author_id"}
        )
    }
)
@IdClass(BookAuthor.BookAuthorId.class)
public class BookAuthor {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @NotBlank
    @Size(max = 50)
    @Column(name = "contribution_role", nullable = false, length = 50)
    private String contributionRole = "AUTHOR";

    public BookAuthor() {
    }

    public BookAuthor(Book book, Author author) {
        this.book = book;
        this.author = author;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Author getAuthor() {
        return author;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getContributionRole() {
        return contributionRole;
    }

    public void setContributionRole(String contributionRole) {
        this.contributionRole = contributionRole;
    }

    public static class BookAuthorId implements Serializable {

        private UUID book;
        private UUID author;

        public BookAuthorId() {
        }

        public BookAuthorId(UUID book, UUID author) {
            this.book = book;
            this.author = author;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) return true;
            if (!(object instanceof BookAuthorId that)) return false;
            return Objects.equals(book, that.book)
                    && Objects.equals(author, that.author);
        }

        @Override
        public int hashCode() {
            return Objects.hash(book, author);
        }
    }
}

