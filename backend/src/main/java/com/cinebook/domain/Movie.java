package com.cinebook.domain;
import jakarta.persistence.*;
@Entity @Table(name="movies") public class Movie {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;public String title;public String genre;public String language;public String certificate;@Column(name="duration_minutes") public int durationMinutes;public String rating;@Column(columnDefinition="text") public String poster;@Column(columnDefinition="text") public String description;}
