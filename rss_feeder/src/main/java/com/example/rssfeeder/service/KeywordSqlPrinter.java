package com.example.rssfeeder.service;

import com.example.rssfeeder.model.ArticleInput;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeywordSqlPrinter {

    private final OpenAiKeywordService openAiKeywordService;

    public KeywordSqlPrinter(OpenAiKeywordService openAiKeywordService) {
        this.openAiKeywordService = openAiKeywordService;
    }

    public void generateAndPrintInsertBlock(ArticleInput articleInput) {
        List<String> keywords;
        try {
            keywords = openAiKeywordService.extractTopKeywords(articleInput);
        } catch (Exception ex) {
            System.out.println("Failed to call OpenAI. Check OPENAI_API_KEY and endpoint settings.");
            System.out.println("Error: " + ex.getMessage());
            return;
        }

        if (keywords.isEmpty()) {
            System.out.println("No keywords were generated. Check OpenAI configuration/API key.");
            return;
        }

        StringBuilder sql = new StringBuilder();
        sql.append("INSERT INTO search_queries (query_used, topic_category, searched)\n");
        sql.append("VALUES\n");

        for (int i = 0; i < keywords.size(); i++) {
            String keyword = keywords.get(i);
            sql.append("('")
                    .append(keyword)
                    .append("', 'GENERAL', FALSE)");

            if (i < keywords.size() - 1) {
                sql.append(",\n");
            } else {
                sql.append(";\n");
            }
        }

        System.out.println(sql);
    }
}
