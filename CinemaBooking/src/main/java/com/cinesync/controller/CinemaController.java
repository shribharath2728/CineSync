package com.cinesync.controller;

import com.cinesync.model.Movie;
import com.cinesync.model.Show;
import com.cinesync.model.Seat;
import com.cinesync.repository.MovieRepository;
import com.cinesync.repository.ShowRepository;
import com.cinesync.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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

    // ── Admin: Add Movie ──────────────────────────────────────────────────────
    @PostMapping("/admin/movies")
    public ResponseEntity<?> addMovie(@RequestBody Movie movie) {
        try {
            Movie saved = movieRepository.save(movie);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ── Admin: Delete Movie ───────────────────────────────────────────────────
    @DeleteMapping("/admin/movies/{id}")
    @Transactional
    public ResponseEntity<?> deleteMovie(@PathVariable Long id) {
        try {
            movieRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Movie deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ── Admin: Schedule Show ──────────────────────────────────────────────────
    @PostMapping("/admin/shows")
    @Transactional
    public ResponseEntity<?> createShow(@RequestBody Map<String, Object> payload) {
        try {
            Long movieId = ((Number) payload.get("movie_id")).longValue();
            Movie movie = movieRepository.findById(movieId)
                    .orElseThrow(() -> new RuntimeException("Movie not found"));

            Show show = Show.builder()
                    .movie(movie)
                    .showDate(LocalDate.parse((String) payload.get("show_date")))
                    .showTime((String) payload.get("show_time"))
                    .screen((String) payload.get("screen"))
                    .theatreName((String) payload.get("theatre_name"))
                    .totalSeats(60) // Standard 60 seats layout
                    .price(((Number) payload.get("price")).doubleValue())
                    .build();

            Show savedShow = showRepository.save(show);

            // Generate seat layout A1-A10, B1-B10, ..., F1-F10
            char row = 'A';
            for (int i = 0; i < 6; i++) {
                for (int col = 1; col <= 10; col++) {
                    Seat seat = Seat.builder()
                            .show(savedShow)
                            .seatNumber(String.valueOf((char)(row + i)) + col)
                            .isBooked(false)
                            .build();
                    seatRepository.save(seat);
                }
            }

            return ResponseEntity.ok(savedShow);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
