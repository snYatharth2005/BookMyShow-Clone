package com.cinebook.domain;
import jakarta.persistence.*;import java.time.OffsetDateTime;
@Entity @Table(name="cinema_shows") public class CinemaShow {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;@ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="movie_id") public Movie movie;@Column(name="theatre_name") public String theatreName;@Column(name="starts_at") public OffsetDateTime startsAt;}
