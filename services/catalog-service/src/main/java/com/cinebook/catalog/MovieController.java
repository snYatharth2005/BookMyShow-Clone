package com.cinebook.catalog;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieRepository movies;

    public MovieController(MovieRepository movies) {
        this.movies = movies;
    }

    public record MovieResponse(Long id, String slug, String title, String synopsis,
                                String language, int durationMinutes) {
        static MovieResponse from(Movie movie) {
            return new MovieResponse(movie.getId(), movie.getSlug(), movie.getTitle(),
                    movie.getSynopsis(), movie.getLanguage(), movie.getDurationMinutes());
        }
    }

    @GetMapping
    public List<MovieResponse> list() {
        return movies.findByStatusOrderByTitleAsc(Movie.Status.PUBLISHED)
                .stream().map(MovieResponse::from).toList();
    }

    @GetMapping("/{id}")
    public MovieResponse detail(@PathVariable Long id) {
        return movies.findByIdAndStatus(id, Movie.Status.PUBLISHED)
                .map(MovieResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not found"));
    }
}
