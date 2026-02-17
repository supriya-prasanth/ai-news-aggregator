package com.ainews.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "articles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 2000)
    private String summary;        // AI generated summary (mock for now)

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private String category;       // technology, world, business

    private String source;         // BBC, TechCrunch, Reuters

    private LocalDateTime publishedAt;

    private LocalDateTime fetchedAt;

    @Column(nullable = false)
    private boolean summarized = false;
}