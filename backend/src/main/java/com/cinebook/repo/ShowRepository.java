package com.cinebook.repo;
import com.cinebook.domain.CinemaShow;import java.util.List;import org.springframework.data.jpa.repository.JpaRepository;
public interface ShowRepository extends JpaRepository<CinemaShow,Long>{List<CinemaShow> findByMovieIdOrderByStartsAtAsc(Long movieId);}
