package com.example.rssfeeder.service;

import com.example.rssfeeder.config.OpenAiProperties;
import com.example.rssfeeder.model.ArticleInput;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OpenAiKeywordService {

    private final WebClient webClient;
    private final OpenAiProperties openAiProperties;

    public OpenAiKeywordService(WebClient.Builder webClientBuilder, OpenAiProperties openAiProperties) {
        this.webClient = webClientBuilder.build();
        this.openAiProperties = openAiProperties;
    }

    public List<String> extractTopKeywords(ArticleInput articleInput) {
        String prompt = buildPrompt(articleInput);

        Map<String, Object> requestBody = Map.of(
                "model", openAiProperties.model(),
                "messages", List.of(
                        Map.of("role", "system", "content", "You return only a clean list of keywords."),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.2
        );

        Map<?, ?> response = webClient.post()
                .uri(openAiProperties.url())
                .header("Authorization", "Bearer " + openAiProperties.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null) {
            return List.of();
        }

        Object choicesObj = response.get("choices");
        if (!(choicesObj instanceof List<?> choices) || choices.isEmpty()) {
            return List.of();
        }

        Object firstChoice = choices.getFirst();
        if (!(firstChoice instanceof Map<?, ?> firstChoiceMap)) {
            return List.of();
        }

        Object messageObj = firstChoiceMap.get("message");
        if (!(messageObj instanceof Map<?, ?> messageMap)) {
            return List.of();
        }

        Object contentObj = messageMap.get("content");
        if (!(contentObj instanceof String content) || content.isBlank()) {
            return List.of();
        }

        return normalizeKeywords(content);
    }

    private String buildPrompt(ArticleInput articleInput) {
        return """
                Imagine you are data analyst , ai engineer , software engineer , seo expert , pro youtuber.
                If you see below tags on good videos, give me top 15 tags or keywords that must be searched further and are viral.

                Return ONLY 15 keywords, one per line, no numbering, no explanation.

                Title:
                %s

                Text:
                %s
                """.formatted(articleInput.title(), articleInput.longText());
    }

    private List<String> normalizeKeywords(String rawContent) {
        String[] lines = rawContent.split("\\R");
        Set<String> deduplicated = new LinkedHashSet<>();

        for (String line : lines) {
            String cleaned = line
                    .replaceFirst("^[-*\\d.)\\s]+", "")
                    .trim();

            if (!cleaned.isBlank()) {
                deduplicated.add(cleaned.replace("'", "''"));
            }

            if (deduplicated.size() == 15) {
                break;
            }
        }

        return new ArrayList<>(deduplicated);
    }
}
