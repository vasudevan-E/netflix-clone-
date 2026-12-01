package com.netflixclone.catalog;

import com.netflixclone.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
    private final TitleRepository titleRepository;
    private final GenreRepository genreRepository;
    private final SeasonRepository seasonRepository;
    private final EpisodeRepository episodeRepository;

    public CatalogController(
            TitleRepository titleRepository,
            GenreRepository genreRepository,
            SeasonRepository seasonRepository,
            EpisodeRepository episodeRepository
    ) {
        this.titleRepository = titleRepository;
        this.genreRepository = genreRepository;
        this.seasonRepository = seasonRepository;
        this.episodeRepository = episodeRepository;
    }

    @GetMapping("/home")
    public CatalogDtos.HomeFeedDto homeFeed() {
        List<CatalogDtos.TitleSummaryDto> featured = titleRepository.findByFeaturedTrueOrderByIdAsc()
                .stream().map(CatalogDtos.TitleSummaryDto::from).toList();

        List<CatalogDtos.GenreRowDto> rows = genreRepository.findAllByOrderByNameAsc().stream()
                .map(genre -> {
                    List<CatalogDtos.TitleSummaryDto> titles = titleRepository.findByGenreSlug(genre.getSlug())
                            .stream().map(CatalogDtos.TitleSummaryDto::from).toList();
                    return new CatalogDtos.GenreRowDto(genre.getName(), genre.getSlug(), titles);
                })
                .filter(row -> !row.titles().isEmpty())
                .toList();

        return new CatalogDtos.HomeFeedDto(featured, rows);
    }

    @GetMapping("/titles/{id}")
    public CatalogDtos.TitleDetailDto titleDetail(@PathVariable Long id) {
        Title title = titleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Title not found"));
        List<CatalogDtos.SeasonDto> seasons = seasonRepository.findByTitleIdOrderBySeasonNumberAsc(id)
                .stream().map(CatalogDtos.SeasonDto::from).toList();
        List<CatalogDtos.EpisodeDto> episodes = episodeRepository.findByTitleIdOrderBySeasonIdAscEpisodeNumberAsc(id)
                .stream().map(CatalogDtos.EpisodeDto::from).toList();
        return new CatalogDtos.TitleDetailDto(CatalogDtos.TitleSummaryDto.from(title), seasons, episodes);
    }

    @GetMapping("/search")
    public List<CatalogDtos.TitleSummaryDto> search(@RequestParam("q") String query) {
        if (query == null || query.isBlank()) {
            return titleRepository.findAll().stream().map(CatalogDtos.TitleSummaryDto::from).toList();
        }
        return titleRepository.findByTitleContainingIgnoreCaseOrderByTitleAsc(query.trim())
                .stream().map(CatalogDtos.TitleSummaryDto::from).toList();
    }

    @GetMapping("/genres")
    public List<CatalogDtos.GenreDto> genres() {
        return genreRepository.findAllByOrderByNameAsc().stream().map(CatalogDtos.GenreDto::from).toList();
    }
}
