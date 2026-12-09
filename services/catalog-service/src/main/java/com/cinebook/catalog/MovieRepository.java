package com.cinebook.catalog;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByStatusOrderByTitleAsc(Movie.Status status);
    Optional<Movie> findByIdAndStatus(Long id, Movie.Status status);
}
