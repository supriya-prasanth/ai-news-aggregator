package com.ainews.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsEvent {

    private Long id;
    private String title;
    private String summary;
    private String category;
    private String source;
    private String url;
    private String publishedAt;

    // Convert Article to NewsEvent easily
    public static NewsEvent fromArticle(Article article) {
        return NewsEvent.builder()
                .id(article.getId())
                .title(article.getTitle())
                .summary(article.getSummary())
                .category(article.getCategory())
                .source(article.getSource())
                .url(article.getUrl())
                .publishedAt(article.getPublishedAt() != null
                        ? article.getPublishedAt().format(
                        DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"))
                        : "")
                .build();
    }
}