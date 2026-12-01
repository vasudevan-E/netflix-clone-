package com.netflixclone.catalog;

import jakarta.persistence.*;

@Entity
@Table(name = "seasons")
public class Season {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title_id", nullable = false)
    private Long titleId;

    @Column(name = "season_number", nullable = false)
    private int seasonNumber;

    @Column(nullable = false)
    private String name;

    public Long getId() { return id; }
    public Long getTitleId() { return titleId; }
    public int getSeasonNumber() { return seasonNumber; }
    public String getName() { return name; }
}
