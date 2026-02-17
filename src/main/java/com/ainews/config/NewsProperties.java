package com.ainews.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "news")
public class NewsProperties {

    private Feeds feeds = new Feeds();
    private long fetchInterval = 1800000;

    @Data
    public static class Feeds {
        private List<String> technology;
        private List<String> world;
        private List<String> business;
    }
}