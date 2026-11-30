package com.artha.controller;

import com.artha.dto.HomepageBook;
import com.artha.dto.openlibrary.OpenLibrarySearchResponse;
import com.artha.integration.OpenLibraryClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Objects;

@Controller
public class HomeController {

    private static final int HOMEPAGE_BOOK_LIMIT = 32;
    private static final int FEATURED_BOOK_LIMIT = 12;

    private final OpenLibraryClient openLibraryClient;

    public HomeController(OpenLibraryClient openLibraryClient) {
        this.openLibraryClient = openLibraryClient;
    }

    @GetMapping("/")
    public String home(Model model) {

        try {
            OpenLibrarySearchResponse response =
                    openLibraryClient.searchBooks(
                            "popular books",
                            1,
                            HOMEPAGE_BOOK_LIMIT
                    );

            List<HomepageBook> books = response == null
                    || response.docs() == null
                    ? List.of()
                    : response.docs().stream()
                            .filter(Objects::nonNull)
                            .filter(book -> book.key() != null
                                    && book.key().matches("/works/OL[0-9]+W"))
                            .filter(book -> book.title() != null
                                    && !book.title().isBlank())
                            .map(book -> new HomepageBook(
                                    book.key().substring("/works/".length()),
                                    book.title(),
                                    book.author_name() == null
                                            || book.author_name().isEmpty()
                                            ? "Unknown author"
                                            : book.author_name().getFirst(),
                                    book.first_publish_year(),
                                    book.cover_i() == null
                                            ? null
                                            : new StringBuilder("https")
                                                    .append(':')
                                                    .append('/')
                                                    .append('/')
                                                    .append("covers.openlibrary.org/b/id/")
                                                    .append(book.cover_i())
                                                    .append("-L.jpg")
                                                    .toString(),
                                    book.subject() == null
                                            || book.subject().isEmpty()
                                            ? "DISCOVER"
                                            : book.subject().getFirst(),
                                    book.edition_count()
                            ))
                            .toList();

            model.addAttribute(
                    "featuredBooks",
                    books.stream()
                            .limit(FEATURED_BOOK_LIMIT)
                            .toList()
            );

            model.addAttribute(
                    "libraryBooks",
                    books.stream()
                            .skip(FEATURED_BOOK_LIMIT)
                            .toList()
            );

            model.addAttribute("catalogueAvailable", true);

        } catch (Exception exception) {
            model.addAttribute("featuredBooks", List.of());
            model.addAttribute("libraryBooks", List.of());
            model.addAttribute("catalogueAvailable", false);
        }

        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register() {
        return "auth/register";
    }
}
