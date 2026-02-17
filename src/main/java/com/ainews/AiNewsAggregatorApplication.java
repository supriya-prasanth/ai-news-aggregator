package com.ainews;

import com.ainews.service.NewsIngestionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableCaching
@ConfigurationPropertiesScan
public class AiNewsAggregatorApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiNewsAggregatorApplication.class, args);
	}

	// Fetch news immediately when app starts
	@Bean
	CommandLineRunner fetchNewsOnStartup(NewsIngestionService newsIngestionService) {
		return args -> {
			newsIngestionService.fetchNow();
		};
	}

}
