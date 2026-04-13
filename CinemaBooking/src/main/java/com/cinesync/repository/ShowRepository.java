package com.cinesync.repository;

import com.cinesync.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieMovieIdOrderByShowDateAscShowTimeAsc(Long movieId);
}
