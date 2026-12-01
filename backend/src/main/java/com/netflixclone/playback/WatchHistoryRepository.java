package com.netflixclone.playback;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WatchHistoryRepository extends JpaRepository<WatchHistory, Long> {
    Optional<WatchHistory> findByProfileIdAndEpisodeId(Long profileId, Long episodeId);
    List<WatchHistory> findByProfileIdAndCompletedFalseOrderByUpdatedAtDesc(Long profileId);
}
