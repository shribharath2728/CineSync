package com.cinesync.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "movies")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long movieId;

    @Column(nullable = false)
    private String title;

    private String genre;
    private int duration;
    private String language;
    private String rating;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String posterUrl;
    private String trailerId;

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("movie")
    private List<Show> shows;
}
