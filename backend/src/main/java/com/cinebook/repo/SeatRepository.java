package com.cinebook.repo;
import com.cinebook.domain.ShowSeat;import java.util.List;import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;import jakarta.persistence.LockModeType;
public interface SeatRepository extends JpaRepository<ShowSeat,Long>{List<ShowSeat> findByShowIdOrderByRowLabelAscSeatNumberAsc(Long showId);@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from ShowSeat s where s.show.id = :showId and s.id in :ids order by s.id") List<ShowSeat> lockRequested(@Param("showId") Long showId,@Param("ids") List<Long> ids);}
