package com.ainews.repository;

import com.ainews.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    // Find all articles by category
    List<Article> findByCategoryOrderByPublishedAtDesc(String category);

    // Find all articles ordered by latest first
    List<Article> findAllByOrderByPublishedAtDesc();

    // Check if article already exists (avoid duplicates)
    Optional<Article> findByUrl(String url);

    // Find articles not yet summarized
    List<Article> findBySummarizedFalse();

    // Find top 50 latest articles
    List<Article> findTop50ByOrderByPublishedAtDesc();

    // 👇 New — Search across title, description and summary
    @Query("SELECT a FROM Article a WHERE " +
            "LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(a.summary) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY a.publishedAt DESC")
    List<Article> searchByKeyword(@Param("keyword") String keyword);

    // 👇 New — Search within a specific category
    @Query("SELECT a FROM Article a WHERE " +
            "a.category = :category AND (" +
            "LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(a.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(a.summary) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "ORDER BY a.publishedAt DESC")
    List<Article> searchByKeywordAndCategory(
            @Param("keyword") String keyword,
            @Param("category") String category);
}