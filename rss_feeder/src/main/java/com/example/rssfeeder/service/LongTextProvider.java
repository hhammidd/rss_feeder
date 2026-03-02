package com.example.rssfeeder.service;

import com.example.rssfeeder.model.ArticleInput;
import org.springframework.stereotype.Component;

@Component
public class LongTextProvider {

    public ArticleInput getHardcodedInput() {
        String title = "AI Automation Trends for Content Creators";

        String longText = """
                AI workflows are changing how creators produce content, especially for YouTube and short-form platforms.
                The biggest channels are combining analytics, trend mining, and workflow automation to post faster.
                Many creators now use AI tools for ideation, script drafting, title optimization, and thumbnail A/B testing.
                Search behavior shows rising demand around practical prompts, monetization strategies, and faceless channel systems.
                Viewers prefer actionable tutorials with measurable results, not generic commentary.
                Viral growth often comes from keyword clusters around niche automation use-cases, low competition opportunities,
                and repeatable production systems.
                New channels gain traction by targeting specific intent terms users actively search for, then publishing in batches.
                """;

        return new ArticleInput(title, longText);
    }
}
