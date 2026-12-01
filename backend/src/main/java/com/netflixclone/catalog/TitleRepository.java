package com.netflixclone.catalog;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TitleRepository extends JpaRepository<Title, Long> {
    @Override
    @EntityGraph(attributePaths = "genres")
    List<Title> findAll();

    @Override
    @EntityGraph(attributePaths = "genres")
    Optional<Title> findById(Long id);

    @EntityGraph(attributePaths = "genres")
    List<Title> findByFeaturedTrueOrderByIdAsc();

    @EntityGraph(attributePaths = "genres")
    @Query("SELECT t FROM Title t JOIN t.genres g WHERE g.slug = :slug ORDER BY t.id ASC")
    List<Title> findByGenreSlug(@Param("slug") String slug);

    @EntityGraph(attributePaths = "genres")
    List<Title> findByTitleContainingIgnoreCaseOrderByTitleAsc(String query);
}
