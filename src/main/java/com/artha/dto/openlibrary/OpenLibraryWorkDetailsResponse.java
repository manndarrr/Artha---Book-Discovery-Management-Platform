package com.artha.dto.openlibrary;

public record OpenLibraryWorkDetailsResponse(

        OpenLibraryWorkResponse work,

        OpenLibraryEditionsResponse editions

) {
}