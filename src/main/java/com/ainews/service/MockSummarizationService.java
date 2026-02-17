package com.ainews.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("dev")
public class MockSummarizationService implements SummarizationService {

    @Override
    public String summarize(String title, String description) {
        // Mock AI summary — replace with real Claude API later
        return "📰 AI Summary: This article covers " + title + ". " +
                "Key developments are highlighted with important implications. " +
                "Read the full article for complete details and analysis.";
    }
}