
package com.artha.service;

import com.artha.entity.Genre;
import com.artha.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GenreService {

    private final GenreRepository genreRepository;

    public GenreService(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    public List<Genre> searchGenres(String name) {
        return genreRepository.findByNameContainingIgnoreCase(name);
    }

    public Optional<Genre> getGenreById(UUID id) {
        return genreRepository.findById(id);
    }

    @Transactional
    public Genre saveGenre(Genre genre) {
        return genreRepository.save(genre);
    }
}

