
package com.artha.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
    name = "book_editions",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_book_editions_isbn10",
            columnNames = "isbn10"
        ),
        @UniqueConstraint(
            name = "uk_book_editions_isbn13",
            columnNames = "isbn13"
        ),
        @UniqueConstraint(
            name = "uk_book_editions_external_source",
            columnNames = {"metadata_source", "external_source_id"}
        )
    },
    indexes = {
        @Index(name = "idx_edition_book", columnList = "book_id"),
        @Index(name = "idx_edition_external_source", columnList = "metadata_source, external_source_id")
    }
)
public class BookEdition {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Size(max = 500)
    @Column(name = "edition_title", length = 500)
    private String editionTitle;

    @Size(max = 500)
    @Column(length = 500)
    private String subtitle;

    @Size(max = 20)
    @Column(length = 20)
    private String language;

    @Size(max = 1000)
    @Column(name = "cover_image_url", length = 1000)
    private String coverImageUrl;

    @Size(max = 50)
    @Column(name = "metadata_source", length = 50)
    private String metadataSource;

    @Size(max = 150)
    @Column(name = "external_source_id", length = 150)
    private String externalSourceId;

    @Size(max = 10)
    @Column(name = "isbn10", length = 10)
    private String isbn10;

    @Size(max = 13)
    @Column(name = "isbn13", length = 13)
    private String isbn13;

    @Size(max = 200)
    @Column(length = 200)
    private String publisher;

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    @Size(max = 50)
    @Column(name = "edition_number", length = 50)
    private String editionNumber;

    @Min(1)
    @Column(name = "page_count")
    private Integer pageCount;

    @NotBlank
    @Size(max = 30)
    @Column(name = "format", nullable = false, length = 30)
    private String format = "UNKNOWN";

    @Size(max = 1000)
    @Column(name = "file_location", length = 1000)
    private String fileLocation;

    @Size(max = 100)
    @Column(name = "file_mime_type", length = 100)
    private String fileMimeType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Size(max = 64)
    @Column(name = "file_checksum", length = 64)
    private String fileChecksum;

    @Column(name = "is_readable", nullable = false)
    private boolean readable = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BookEdition() {
    }

    public UUID getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getEditionTitle() {
        return editionTitle;
    }

    public void setEditionTitle(String editionTitle) {
        this.editionTitle = editionTitle;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public String getMetadataSource() {
        return metadataSource;
    }

    public void setMetadataSource(String metadataSource) {
        this.metadataSource = metadataSource;
    }

    public String getExternalSourceId() {
        return externalSourceId;
    }

    public void setExternalSourceId(String externalSourceId) {
        this.externalSourceId = externalSourceId;
    }

    public String getIsbn10() {
        return isbn10;
    }

    public void setIsbn10(String isbn10) {
        this.isbn10 = isbn10;
    }

    public String getIsbn13() {
        return isbn13;
    }

    public void setIsbn13(String isbn13) {
        this.isbn13 = isbn13;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public LocalDate getPublicationDate() {
        return publicationDate;
    }

    public void setPublicationDate(LocalDate publicationDate) {
        this.publicationDate = publicationDate;
    }

    public String getEditionNumber() {
        return editionNumber;
    }

    public void setEditionNumber(String editionNumber) {
        this.editionNumber = editionNumber;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getFileLocation() {
        return fileLocation;
    }

    public void setFileLocation(String fileLocation) {
        this.fileLocation = fileLocation;
    }

    public String getFileMimeType() {
        return fileMimeType;
    }

    public void setFileMimeType(String fileMimeType) {
        this.fileMimeType = fileMimeType;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(Long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public String getFileChecksum() {
        return fileChecksum;
    }

    public void setFileChecksum(String fileChecksum) {
        this.fileChecksum = fileChecksum;
    }

    public boolean isReadable() {
        return readable;
    }

    public void setReadable(boolean readable) {
        this.readable = readable;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
