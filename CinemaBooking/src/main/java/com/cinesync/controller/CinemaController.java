package com.cinesync.controller;

import com.cinesync.model.Movie;
import com.cinesync.model.Show;
import com.cinesync.model.Seat;
import com.cinesync.repository.MovieRepository;
import com.cinesync.repository.ShowRepository;
import com.cinesync.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CinemaController {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;

    @GetMapping("/movies")
    public List<Movie> getAllMovies() {
        return movieRepository.findAllByOrderByTitleAsc();
    }

    @GetMapping("/shows")
    public List<Show> getShowsForMovie(@RequestParam Long movie_id) {
        return showRepository.findByMovieMovieIdOrderByShowDateAscShowTimeAsc(movie_id);
    }

    @GetMapping("/seats")
    public List<Seat> getSeatsForShow(@RequestParam Long show_id) {
        return seatRepository.findByShowShowIdOrderBySeatNumberAsc(show_id);
    }
}
