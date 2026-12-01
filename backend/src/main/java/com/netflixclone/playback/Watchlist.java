package com.netflixclone.playback;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "watchlist")
public class Watchlist {
    @EmbeddedId
    private WatchlistId id;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt = Instant.now();

    public Watchlist() {}

    public Watchlist(Long profileId, Long titleId) {
        this.id = new WatchlistId(profileId, titleId);
    }

    public WatchlistId getId() { return id; }
    public Instant getAddedAt() { return addedAt; }
}
