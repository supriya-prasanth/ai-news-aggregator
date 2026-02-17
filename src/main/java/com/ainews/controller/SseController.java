package com.ainews.controller;

import com.ainews.model.NewsEvent;
import com.ainews.service.NewsStreamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import java.time.Duration;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class SseController {

    private final NewsStreamService newsStreamService;

    @GetMapping(value = "/news-stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<NewsEvent>> streamNews() {
        log.info("🔌 New browser connected to live feed");

        // Merge news events with a heartbeat every 30 seconds
        // (heartbeat keeps the connection alive)
        Flux<ServerSentEvent<NewsEvent>> newsEvents = newsStreamService
                .getNewsStream()
                .map(event -> ServerSentEvent.<NewsEvent>builder()
                        .event("new-article")
                        .data(event)
                        .build());

        Flux<ServerSentEvent<NewsEvent>> heartbeat = Flux
                .interval(Duration.ofSeconds(30))
                .map(tick -> ServerSentEvent.<NewsEvent>builder()
                        .event("heartbeat")
                        .data(new NewsEvent())
                        .build());

        return Flux.merge(newsEvents, heartbeat);
    }
}