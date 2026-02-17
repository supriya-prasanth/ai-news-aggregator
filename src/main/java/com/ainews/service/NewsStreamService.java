package com.ainews.service;

import com.ainews.model.NewsEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Service
@Slf4j
public class NewsStreamService {

    // This is our live event bus — anyone can push to it
    // and all connected browsers will receive it
    private final Sinks.Many<NewsEvent> sink = Sinks
            .many()
            .multicast()
            .onBackpressureBuffer();

    // Called by NewsIngestionService when a new article arrives
    public void publishArticle(NewsEvent event) {
        log.info("📡 Publishing live event: {}", event.getTitle());
        sink.tryEmitNext(event);
    }

    // Browser connects here to receive live events
    public Flux<NewsEvent> getNewsStream() {
        return sink.asFlux();
    }
}