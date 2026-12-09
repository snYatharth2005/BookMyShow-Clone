package com.cinebook.cinema;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ShowController.class)
class ShowControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean ShowRepository shows;
    @MockitoBean Clock clock;

    @Test
    void requestsOnlyUpcomingShowsForSelectedMovie() throws Exception {
        Instant now = Instant.parse("2026-12-09T10:00:00Z");
        when(clock.instant()).thenReturn(now);
        when(shows.findByMovieIdAndStartsAtAfterOrderByStartsAtAsc(7L, now)).thenReturn(List.of());

        mvc.perform(get("/api/shows?movieId=7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        verify(shows).findByMovieIdAndStartsAtAfterOrderByStartsAtAsc(7L, now);
    }
}
