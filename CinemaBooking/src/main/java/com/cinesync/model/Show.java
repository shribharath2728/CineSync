package com.cinesync.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "shows")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long showId;

    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("shows")
    private Movie movie;

    @Column(nullable = false)
    private java.time.LocalDate showDate;

    @Column(nullable = false)
    private String showTime;

    private String screen;
    private String theatreName;
    private int totalSeats;
    private double price;

    @OneToMany(mappedBy = "show", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("show")
    private List<Seat> seats;
}
