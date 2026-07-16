package com.cinesync.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "seats")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seatId;

    @ManyToOne
    @JoinColumn(name = "show_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("seats")
    private Show show;

    @Column(nullable = false)
    private String seatNumber;

    @Column(nullable = false)
    private boolean isBooked;

    private Long lockedUserId;
    private java.time.LocalDateTime lockTime;

    @Transient
    @com.fasterxml.jackson.annotation.JsonProperty("is_locked")
    public boolean isLocked() {
        return lockedUserId != null && lockTime != null && 
               lockTime.isAfter(java.time.LocalDateTime.now().minusMinutes(2));
    }
}
