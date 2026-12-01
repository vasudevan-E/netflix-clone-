package com.netflixclone.catalog;

import jakarta.persistence.*;

@Entity
@Table(name = "episodes")
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title_id", nullable = false)
    private Long titleId;

    @Column(name = "season_id")
    private Long seasonId;

    @Column(name = "episode_number", nullable = false)
    private int episodeNumber;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String synopsis;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    @Column(name = "manifest_url", nullable = false)
    private String manifestUrl;

    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    @Column(nullable = false)
    private String status;

    public Long getId() { return id; }
    public Long getTitleId() { return titleId; }
    public Long getSeasonId() { return seasonId; }
    public int getEpisodeNumber() { return episodeNumber; }
    public String getName() { return name; }
    public String getSynopsis() { return synopsis; }
    public int getDurationSeconds() { return durationSeconds; }
    public String getManifestUrl() { return manifestUrl; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public String getStatus() { return status; }
}
