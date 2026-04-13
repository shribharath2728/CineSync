package com.cinesync.controller;

import com.cinesync.model.Booking;
import com.cinesync.repository.BookingRepository;
import com.cinesync.service.BookingService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    @PostMapping("/lock_seat")
    public ResponseEntity<?> lockSeat(@RequestBody Map<String, Object> payload) {
        Long showId = ((Number) payload.get("show_id")).longValue();
        Long userId = ((Number) payload.get("user_id")).longValue();
        String seat = (String) payload.get("seat_number");

        if (bookingService.lockSeat(showId, seat, userId)) {
            return ResponseEntity.ok(Map.of("status", "locked"));
        } else {
            return ResponseEntity.status(409).body(Map.of("error", "Seat locked by another user"));
        }
    }

    @PostMapping("/unlock_seat")
    public ResponseEntity<?> unlockSeat(@RequestBody Map<String, Object> payload) {
        Long showId = ((Number) payload.get("show_id")).longValue();
        Long userId = ((Number) payload.get("user_id")).longValue();
        String seat = (String) payload.get("seat_number");
        bookingService.unlockSeat(showId, seat, userId);
        return ResponseEntity.ok(Map.of("status", "unlocked"));
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookTickets(@RequestBody Map<String, Object> payload) {
        try {
            Long userId = ((Number) payload.get("user_id")).longValue();
            Long showId = ((Number) payload.get("show_id")).longValue();
            String seatNumbers = (String) payload.get("seat_numbers");
            double totalPrice = ((Number) payload.get("total_price")).doubleValue();
            int creditsUsed = payload.containsKey("credits_used") ? ((Number) payload.get("credits_used")).intValue() : 0;

            Booking booking = bookingService.bookTickets(userId, showId, seatNumbers, totalPrice, creditsUsed);
            int creditsEarned = (int) ((totalPrice - creditsUsed) * 0.05);
            return ResponseEntity.ok(Map.of("status", "success", "credits_earned", creditsEarned, "booking_id", booking.getBookingId()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/mybookings")
    public List<Booking> getMyBookings(@RequestParam Long user_id) {
        return bookingRepository.findByUserUserIdOrderByBookedAtDesc(user_id);
    }
}
