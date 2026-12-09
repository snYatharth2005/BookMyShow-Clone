package com.cinebook.cinema;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "shows")
public class Show {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "movie_id", nullable = false)
    private Long movieId;

    @Column(name = "cinema_name", nullable = false, length = 160)
    private String cinemaName;

    @Column(name = "screen_name", nullable = false, length = 80)
    private String screenName;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    protected Show() { }

    public Long getId() { return id; }
    public Long getMovieId() { return movieId; }
    public String getCinemaName() { return cinemaName; }
    public String getScreenName() { return screenName; }
    public Instant getStartsAt() { return startsAt; }
}
