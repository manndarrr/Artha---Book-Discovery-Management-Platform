package com.artha.dto;

public record HomepageBook(
        String workId,
        String title,
        String author,
        Integer firstPublishYear,
        String coverUrl,
        String category,
        Integer editionCount
) {
    public String getOpenLibraryUrl() {
        return new StringBuilder("https")
                .append(':')
                .append('/')
                .append('/')
                .append("openlibrary.org/works/")
                .append(workId)
                .toString();
    }
}
