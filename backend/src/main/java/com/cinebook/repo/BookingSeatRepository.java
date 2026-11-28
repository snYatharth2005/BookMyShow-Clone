package com.cinebook.repo;
import com.cinebook.domain.BookingSeat;import org.springframework.data.jpa.repository.JpaRepository;
public interface BookingSeatRepository extends JpaRepository<BookingSeat,BookingSeat.Key>{}
