package com.netflixclone.playback;

import com.netflixclone.auth.ProfileRepository;
import com.netflixclone.auth.User;
import com.netflixclone.billing.SubscriptionRepository;
import com.netflixclone.catalog.*;
import com.netflixclone.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PlaybackController {
    private final EpisodeRepository episodeRepository;
    private final TitleRepository titleRepository;
    private final ProfileRepository profileRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final WatchHistoryRepository watchHistoryRepository;
    private final WatchlistRepository watchlistRepository;

    public PlaybackController(
            EpisodeRepository episodeRepository,
            TitleRepository titleRepository,
            ProfileRepository profileRepository,
            SubscriptionRepository subscriptionRepository,
            WatchHistoryRepository watchHistoryRepository,
            WatchlistRepository watchlistRepository
    ) {
        this.episodeRepository = episodeRepository;
        this.titleRepository = titleRepository;
        this.profileRepository = profileRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.watchHistoryRepository = watchHistoryRepository;
        this.watchlistRepository = watchlistRepository;
    }

    public record PlaybackInfo(
            Long episodeId,
            Long titleId,
            String titleName,
            String episodeName,
            String manifestUrl,
            int durationSeconds,
            int resumeAtSeconds
    ) {}

    public record ProgressRequest(
            @NotNull Long profileId,
            @NotNull Long episodeId,
            @Min(0) int progressSeconds,
            boolean completed
    ) {}

    public record ContinueWatchingItem(
            Long episodeId,
            Long titleId,
            String title,
            String episodeName,
            String posterUrl,
            String backdropUrl,
            int progressSeconds,
            int durationSeconds
    ) {}

    @GetMapping("/playback/episodes/{episodeId}")
    public PlaybackInfo getPlaybackInfo(
            @AuthenticationPrincipal User user,
            @PathVariable Long episodeId,
            @RequestParam Long profileId
    ) {
        verifyProfileOwnership(user, profileId);
        subscriptionRepository.findFirstByUserIdAndStatusOrderByIdDesc(user.getId(), "ACTIVE")
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Active subscription required to stream"));

        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Episode not found"));
        Title title = titleRepository.findById(episode.getTitleId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Title not found"));

        int resumeAt = watchHistoryRepository.findByProfileIdAndEpisodeId(profileId, episodeId)
                .map(wh -> wh.isCompleted() ? 0 : wh.getProgressSeconds())
                .orElse(0);

        return new PlaybackInfo(
                episode.getId(),
                title.getId(),
                title.getTitle(),
                episode.getName(),
                episode.getManifestUrl(),
                episode.getDurationSeconds(),
                resumeAt
        );
    }

    @PostMapping("/playback/progress")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProgress(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ProgressRequest req
    ) {
        verifyProfileOwnership(user, req.profileId());
        WatchHistory history = watchHistoryRepository.findByProfileIdAndEpisodeId(req.profileId(), req.episodeId())
                .orElseGet(() -> {
                    WatchHistory wh = new WatchHistory();
                    wh.setProfileId(req.profileId());
                    wh.setEpisodeId(req.episodeId());
                    return wh;
                });
        history.setProgressSeconds(req.progressSeconds());
        history.setCompleted(req.completed());
        history.setUpdatedAt(Instant.now());
        watchHistoryRepository.save(history);
    }

    @GetMapping("/playback/continue-watching")
    public List<ContinueWatchingItem> continueWatching(
            @AuthenticationPrincipal User user,
            @RequestParam Long profileId
    ) {
        verifyProfileOwnership(user, profileId);
        return watchHistoryRepository.findByProfileIdAndCompletedFalseOrderByUpdatedAtDesc(profileId).stream()
                .map(wh -> {
                    Episode ep = episodeRepository.findById(wh.getEpisodeId()).orElse(null);
                    if (ep == null) return null;
                    Title t = titleRepository.findById(ep.getTitleId()).orElse(null);
                    if (t == null) return null;
                    return new ContinueWatchingItem(
                            ep.getId(), t.getId(), t.getTitle(), ep.getName(),
                            t.getPosterUrl(), t.getBackdropUrl(),
                            wh.getProgressSeconds(), ep.getDurationSeconds()
                    );
                })
                .filter(item -> item != null)
                .toList();
    }

    @GetMapping("/watchlist")
    public List<CatalogDtos.TitleSummaryDto> getWatchlist(
            @AuthenticationPrincipal User user,
            @RequestParam Long profileId
    ) {
        verifyProfileOwnership(user, profileId);
        return watchlistRepository.findByIdProfileIdOrderByAddedAtDesc(profileId).stream()
                .map(wl -> titleRepository.findById(wl.getId().getTitleId()).orElse(null))
                .filter(t -> t != null)
                .map(CatalogDtos.TitleSummaryDto::from)
                .toList();
    }

    @PostMapping("/watchlist/{titleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addToWatchlist(
            @AuthenticationPrincipal User user,
            @PathVariable Long titleId,
            @RequestParam Long profileId
    ) {
        verifyProfileOwnership(user, profileId);
        if (!titleRepository.existsById(titleId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Title not found");
        }
        WatchlistId id = new WatchlistId(profileId, titleId);
        if (!watchlistRepository.existsById(id)) {
            watchlistRepository.save(new Watchlist(profileId, titleId));
        }
    }

    @DeleteMapping("/watchlist/{titleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromWatchlist(
            @AuthenticationPrincipal User user,
            @PathVariable Long titleId,
            @RequestParam Long profileId
    ) {
        verifyProfileOwnership(user, profileId);
        watchlistRepository.deleteById(new WatchlistId(profileId, titleId));
    }

    private void verifyProfileOwnership(User user, Long profileId) {
        profileRepository.findByIdAndUserId(profileId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Profile does not belong to user"));
    }
}
