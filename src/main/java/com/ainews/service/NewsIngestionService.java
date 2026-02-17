package com.ainews.service;

import com.ainews.config.NewsProperties;
import com.ainews.model.Article;
import com.ainews.model.NewsEvent;
import com.ainews.repository.ArticleRepository;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class NewsIngestionService {

    private final ArticleRepository articleRepository;
    private final SummarizationService summarizationService;
    private final NewsProperties newsProperties;
    private final NewsStreamService newsStreamService;

    @Scheduled(fixedRateString = "${news.fetch-interval}")
    public void fetchAllNews() {
        log.info("🔄 Starting news fetch cycle...");

        fetchFeedsForCategory(newsProperties.getFeeds().getTechnology(), "technology");
        fetchFeedsForCategory(newsProperties.getFeeds().getWorld(), "world");
        fetchFeedsForCategory(newsProperties.getFeeds().getBusiness(), "business");

        log.info("✅ News fetch cycle complete!");
    }

    private void fetchFeedsForCategory(List<String> feedUrls, String category) {
        if (feedUrls == null) return;

        for (String feedUrl : feedUrls) {
            try {
                log.info("📡 Fetching feed: {}", feedUrl);
                SyndFeedInput input = new SyndFeedInput();
                SyndFeed feed = input.build(new XmlReader(new URL(feedUrl)));

                for (SyndEntry entry : feed.getEntries()) {
                    saveArticleIfNotExists(entry, category, feed.getTitle());
                }

            } catch (Exception e) {
                log.error("❌ Failed to fetch feed {}: {}", feedUrl, e.getMessage());
            }
        }
    }

    private void saveArticleIfNotExists(SyndEntry entry,
                                        String category,
                                        String source) {
        String url = entry.getLink();
        if (url == null) return;

        // Skip if article already exists
        if (articleRepository.findByUrl(url).isPresent()) {
            return;
        }

        String title = entry.getTitle();
        String description = entry.getDescription() != null
                ? entry.getDescription().getValue()
                : "";

        // Generate AI summary
        String summary = summarizationService.summarize(title, description);

        LocalDateTime publishedAt = entry.getPublishedDate() != null
                ? entry.getPublishedDate()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                : LocalDateTime.now();

        Article article = Article.builder()
                .title(title)
                .description(description)
                .summary(summary)
                .url(url)
                .category(category)
                .source(source)
                .publishedAt(publishedAt)
                .fetchedAt(LocalDateTime.now())
                .summarized(true)
                .build();

        Article saved = articleRepository.save(article);
        log.info("💾 Saved article: {}", title);

        newsStreamService.publishArticle(
                NewsEvent.fromArticle(saved));
    }

    public void fetchNow() {
        fetchAllNews();
    }
}