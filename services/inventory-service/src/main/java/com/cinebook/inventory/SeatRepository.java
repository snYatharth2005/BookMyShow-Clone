package com.cinebook.inventory;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByShowIdOrderByRowLabelAscSeatNumberAsc(Long showId);
    List<ShowSeat> findByReservationIdOrderByIdAsc(UUID reservationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ShowSeat s where s.showId = :showId and s.id in :ids order by s.id")
    List<ShowSeat> lockRequested(@Param("showId") Long showId, @Param("ids") List<Long> ids);
}
