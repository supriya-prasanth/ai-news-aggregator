package com.ainews.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("prod")
@Slf4j
@RequiredArgsConstructor
public class ClaudeSummarizationService implements SummarizationService {

    private final AnthropicChatModel chatModel;

    @Override
    public String summarize(String title, String description) {
        try {
            log.info("🤖 Asking Claude to summarize: {}", title);

            String prompt = """
                    Summarize this news article in exactly 2-3 sentences.
                    Be concise, factual and informative.
                    Do not start with "This article" or "The article".
                    Just give the key facts directly.
                    
                    Title: %s
                    
                    Content: %s
                    """.formatted(title, truncate(description, 500));

            Prompt claudePrompt = new Prompt(new UserMessage(prompt));

            String summary = chatModel.call(claudePrompt)
                    .getResult()
                    .getOutput()
                    .getText();

            log.info("✅ Claude summary generated for: {}", title);
            return summary;

        } catch (Exception e) {
            log.error("❌ Claude API error for '{}': {}",
                    title, e.getMessage());
            // Graceful fallback if Claude API fails
            return "📰 " + title +
                    " — Read the full article for details.";
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null || text.isEmpty()) return "";
        // Strip HTML tags if any
        String clean = text.replaceAll("<[^>]*>", "");
        return clean.length() > maxLength
                ? clean.substring(0, maxLength) + "..."
                : clean;
    }
}