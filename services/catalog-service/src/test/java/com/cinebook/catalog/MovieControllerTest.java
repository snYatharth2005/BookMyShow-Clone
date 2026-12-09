package com.cinebook.catalog;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MovieController.class)
class MovieControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean MovieRepository movies;

    @Test
    void listIsEmptyWhenNoMoviesArePublished() throws Exception {
        when(movies.findByStatusOrderByTitleAsc(Movie.Status.PUBLISHED)).thenReturn(List.of());
        mvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void unpublishedMovieCannotBeReadThroughPublicEndpoint() throws Exception {
        when(movies.findByIdAndStatus(42L, Movie.Status.PUBLISHED)).thenReturn(Optional.empty());
        mvc.perform(get("/api/movies/42")).andExpect(status().isNotFound());
    }
}
