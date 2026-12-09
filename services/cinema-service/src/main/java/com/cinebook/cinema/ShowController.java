package com.cinebook.cinema;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shows")
public class ShowController {
    private final ShowRepository shows;
    private final Clock clock;

    public ShowController(ShowRepository shows, Clock clock) {
        this.shows = shows;
        this.clock = clock;
    }

    public record ShowResponse(Long id, Long movieId, String cinemaName,
                               String screenName, Instant startsAt) {
        static ShowResponse from(Show show) {
            return new ShowResponse(show.getId(), show.getMovieId(), show.getCinemaName(),
                    show.getScreenName(), show.getStartsAt());
        }
    }

    @GetMapping
    public List<ShowResponse> upcoming(@RequestParam Long movieId) {
        return shows.findByMovieIdAndStartsAtAfterOrderByStartsAtAsc(movieId, clock.instant())
                .stream().map(ShowResponse::from).toList();
    }

    @Configuration
    static class TimeConfiguration {
        @Bean Clock clock() { return Clock.systemUTC(); }
    }
}
