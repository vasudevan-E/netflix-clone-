package com.netflixclone.playback;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WatchlistRepository extends JpaRepository<Watchlist, WatchlistId> {
    List<Watchlist> findByIdProfileIdOrderByAddedAtDesc(Long profileId);
}
