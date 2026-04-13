package com.cinesync.repository;

import com.cinesync.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByShowShowIdOrderBySeatNumberAsc(Long showId);
}
