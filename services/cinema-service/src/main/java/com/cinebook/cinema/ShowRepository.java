package com.cinebook.cinema;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieIdAndStartsAtAfterOrderByStartsAtAsc(Long movieId, Instant now);
}
