package com.netflixclone.catalog;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "titles")
public class Title {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String synopsis;

    @Column(name = "release_year", nullable = false)
    private int releaseYear;

    @Column(name = "maturity_rating", nullable = false)
    private String maturityRating;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "poster_url", nullable = false)
    private String posterUrl;

    @Column(name = "backdrop_url", nullable = false)
    private String backdropUrl;

    @Column(name = "trailer_url")
    private String trailerUrl;

    @Column(nullable = false)
    private boolean featured;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "title_genres",
            joinColumns = @JoinColumn(name = "title_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private Set<Genre> genres = new HashSet<>();

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getSynopsis() { return synopsis; }
    public int getReleaseYear() { return releaseYear; }
    public String getMaturityRating() { return maturityRating; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public String getPosterUrl() { return posterUrl; }
    public String getBackdropUrl() { return backdropUrl; }
    public String getTrailerUrl() { return trailerUrl; }
    public boolean isFeatured() { return featured; }
    public Set<Genre> getGenres() { return genres; }
}
