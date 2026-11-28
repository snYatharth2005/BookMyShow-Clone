package com.cinebook.repo;
import com.cinebook.domain.Movie;import org.springframework.data.jpa.repository.JpaRepository;
public interface MovieRepository extends JpaRepository<Movie,Long>{}
