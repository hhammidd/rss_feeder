package com.example.rssfeeder;

import com.example.rssfeeder.model.ArticleInput;
import com.example.rssfeeder.service.KeywordSqlPrinter;
import com.example.rssfeeder.service.LongTextProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RssFeederApplication {

    public static void main(String[] args) {
        SpringApplication.run(RssFeederApplication.class, args);
    }

    @Bean
    @ConditionalOnProperty(name = "app.runner.enabled", havingValue = "true", matchIfMissing = true)
    CommandLineRunner run(LongTextProvider longTextProvider, KeywordSqlPrinter keywordSqlPrinter) {
        return args -> {
            ArticleInput articleInput = longTextProvider.getHardcodedInput();
            keywordSqlPrinter.generateAndPrintInsertBlock(articleInput);
        };
    }
}
