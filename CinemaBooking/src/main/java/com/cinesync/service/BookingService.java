package com.cinesync.service;

import com.cinesync.model.*;
import com.cinesync.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;
    private final ShowRepository showRepository;

    @Transactional
    public boolean lockSeat(Long showId, String seatNumber, Long userId) {
        List<Seat> seats = seatRepository.findByShowShowIdOrderBySeatNumberAsc(showId);
        Seat targetSeat = seats.stream()
                .filter(s -> s.getSeatNumber().equals(seatNumber))
                .findFirst()
                .orElse(null);

        if (targetSeat == null || targetSeat.isBooked()) return false;

        // If locked by someone else and lock is still fresh (< 2 mins)
        if (targetSeat.getLockedUserId() != null && 
            !targetSeat.getLockedUserId().equals(userId) &&
            targetSeat.getLockTime().isAfter(LocalDateTime.now().minusMinutes(2))) {
            return false;
        }

        targetSeat.setLockedUserId(userId);
        targetSeat.setLockTime(LocalDateTime.now());
        seatRepository.save(targetSeat);
        return true;
    }

    @Transactional
    public void unlockSeat(Long showId, String seatNumber, Long userId) {
        List<Seat> seats = seatRepository.findByShowShowIdOrderBySeatNumberAsc(showId);
        seats.stream()
                .filter(s -> s.getSeatNumber().equals(seatNumber) && userId.equals(s.getLockedUserId()))
                .findFirst()
                .ifPresent(s -> {
                    s.setLockedUserId(null);
                    s.setLockTime(null);
                    seatRepository.save(s);
                });
    }

    @Transactional
    public Booking bookTickets(Long userId, Long showId, String seatNumbers, double totalPrice, int creditsUsed) throws Exception {
        User user = userRepository.findById(userId).orElseThrow(() -> new Exception("User not found"));
        Show show = showRepository.findById(showId).orElseThrow(() -> new Exception("Show not found"));

        String[] seatArr = seatNumbers.split(",");
        for (String num : seatArr) {
            String cleanNum = num.trim();
            Seat seat = seatRepository.findByShowShowIdOrderBySeatNumberAsc(showId).stream()
                    .filter(s -> s.getSeatNumber().equals(cleanNum))
                    .findFirst()
                    .orElseThrow(() -> new Exception("Seat " + cleanNum + " not found"));

            if (seat.isBooked()) throw new Exception("Seat " + cleanNum + " already booked");
            
            // Check if locked by user
            if (seat.getLockedUserId() != null && !seat.getLockedUserId().equals(userId) &&
                seat.getLockTime().isAfter(LocalDateTime.now().minusMinutes(2))) {
                throw new Exception("Seat " + cleanNum + " is locked by another user");
            }
            
            seat.setBooked(true);
            seat.setLockedUserId(null);
            seat.setLockTime(null);
            seatRepository.save(seat);
        }

        // Calculate credits
        int creditsEarned = (int) ((totalPrice - creditsUsed) * 0.05);
        user.setCyberCredits(user.getCyberCredits() - creditsUsed + creditsEarned);
        userRepository.save(user);

        Booking booking = Booking.builder()
                .user(user)
                .show(show)
                .seatNumbers(seatNumbers)
                .totalPrice(totalPrice - creditsUsed)
                .status("CONFIRMED")
                .build();

        return bookingRepository.save(booking);
    }
}
