package com.netflixclone.catalog;

import java.util.List;

public final class CatalogDtos {
    private CatalogDtos() {}

    public record GenreDto(Long id, String name, String slug) {
        public static GenreDto from(Genre g) {
            return new GenreDto(g.getId(), g.getName(), g.getSlug());
        }
    }

    public record TitleSummaryDto(
            Long id,
            String type,
            String title,
            String synopsis,
            int releaseYear,
            String maturityRating,
            Integer durationMinutes,
            String posterUrl,
            String backdropUrl,
            boolean featured,
            List<String> genres
    ) {
        public static TitleSummaryDto from(Title t) {
            return new TitleSummaryDto(
                    t.getId(),
                    t.getType(),
                    t.getTitle(),
                    t.getSynopsis(),
                    t.getReleaseYear(),
                    t.getMaturityRating(),
                    t.getDurationMinutes(),
                    t.getPosterUrl(),
                    t.getBackdropUrl(),
                    t.isFeatured(),
                    t.getGenres().stream().map(Genre::getName).sorted().toList()
            );
        }
    }

    public record EpisodeDto(
            Long id,
            Long titleId,
            Long seasonId,
            int episodeNumber,
            String name,
            String synopsis,
            int durationSeconds,
            String thumbnailUrl,
            String status
    ) {
        public static EpisodeDto from(Episode e) {
            return new EpisodeDto(
                    e.getId(), e.getTitleId(), e.getSeasonId(), e.getEpisodeNumber(),
                    e.getName(), e.getSynopsis(), e.getDurationSeconds(),
                    e.getThumbnailUrl(), e.getStatus()
            );
        }
    }

    public record SeasonDto(Long id, int seasonNumber, String name) {
        public static SeasonDto from(Season s) {
            return new SeasonDto(s.getId(), s.getSeasonNumber(), s.getName());
        }
    }

    public record TitleDetailDto(
            TitleSummaryDto title,
            List<SeasonDto> seasons,
            List<EpisodeDto> episodes
    ) {}

    public record GenreRowDto(String genre, String slug, List<TitleSummaryDto> titles) {}

    public record HomeFeedDto(
            List<TitleSummaryDto> featured,
            List<GenreRowDto> rows
    ) {}
}
