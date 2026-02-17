package com.ainews.controller;

import com.ainews.model.Article;
import com.ainews.model.NewsEvent;
import com.ainews.repository.ArticleRepository;
import com.ainews.service.NewsIngestionService;
import com.ainews.service.NewsStreamService;
import com.ainews.service.SummarizationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@Slf4j
@RequiredArgsConstructor
public class NewsController {

    private final ArticleRepository articleRepository;
    private final NewsIngestionService newsIngestionService;
    private final NewsStreamService newsStreamService;
    private final SummarizationService summarizationService;


    // Main news feed — now supports search + category filter together
    @GetMapping("/")
    public String index(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            Model model) {

        List<Article> articles;

        // Search + category filter combined
        if (search != null && !search.trim().isEmpty()) {
            if (category != null && !category.isEmpty()) {
                articles = articleRepository
                        .searchByKeywordAndCategory(search.trim(), category);
            } else {
                articles = articleRepository
                        .searchByKeyword(search.trim());
            }
        } else if (category != null && !category.isEmpty()) {
            articles = articleRepository
                    .findByCategoryOrderByPublishedAtDesc(category);
        } else {
            articles = articleRepository
                    .findTop50ByOrderByPublishedAtDesc();
        }

        model.addAttribute("articles", articles);
        model.addAttribute("selectedCategory",
                category != null ? category : "all");
        model.addAttribute("searchQuery",
                search != null ? search : "");
        model.addAttribute("totalCount", articles.size());
        model.addAttribute("isSearching",
                search != null && !search.trim().isEmpty());

        return "index";
    }

    // Article detail page
    @GetMapping("/article/{id}")
    public String articleDetail(
            @PathVariable Long id,
            Model model) {

        articleRepository.findById(id).ifPresent(article -> {
            model.addAttribute("article", article);
        });

        return "article";
    }

    @GetMapping("/re-summarize")
    @ResponseBody
    public String reSummarize() {
        log.info("🔄 Starting re-summarization of all articles...");
        List<Article> articles = articleRepository.findAll();
        int count = 0;

        for (Article article : articles) {
            try {
                String newSummary = summarizationService
                        .summarize(article.getTitle(),
                                article.getDescription());
                article.setSummary(newSummary);
                article.setSummarized(true);
                articleRepository.save(article);
                count++;

                log.info("✅ Re-summarized ({}/{}): {}",
                        count, articles.size(), article.getTitle());

                // Small delay to avoid Claude rate limiting
                Thread.sleep(200);

            } catch (Exception e) {
                log.error("❌ Failed article {}: {}",
                        article.getId(), e.getMessage());
            }
        }

        return "✅ Done! Re-summarized " + count +
                " articles with real Claude AI!";
    }

    // Temporary test endpoint — triggers a fresh fetch right now
    @GetMapping("/fetch-now")
    @ResponseBody
    public String fetchNow() {
        newsIngestionService.fetchNow();
        return "✅ Fetch triggered! Watch your news feed for new articles!";
    }

    @GetMapping("/test-sse")
    @ResponseBody
    public String testSse() {
        // Create a fake new article and push it live
        Article testArticle = Article.builder()
                .id(999L)
                .title("🔴 LIVE TEST — Real-time SSE is Working! "
                        + System.currentTimeMillis())
                .summary("This article was pushed live via " +
                        "Server-Sent Events without any page refresh. " +
                        "Real-time feed is working perfectly!")
                .category("technology")
                .source("SSE Test")
                .url("http://localhost:8080")
                .publishedAt(LocalDateTime.now())
                .fetchedAt(LocalDateTime.now())
                .summarized(true)
                .build();

        newsStreamService.publishArticle(
                NewsEvent.fromArticle(testArticle));

        return "✅ Test article pushed to live feed! " +
                "Check your main page!";
    }
}