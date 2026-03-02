# rss_feeder (Spring Boot + PostgreSQL + Grafana-ready metrics)

This project does the following:
- Uses a hardcoded `title` + `longText` (for now).
- Calls OpenAI to get top 15 viral/search-worthy keywords.
- Prints SQL insert statements in this format:

```sql
INSERT INTO search_queries (query_used, topic_category, searched)
VALUES
('<keyword>', 'GENERAL', FALSE),
('<keyword>', 'GENERAL', FALSE);
```

- Connects to PostgreSQL.
- Exposes Prometheus metrics endpoint for Grafana pipelines.

## Requirements
- Java 25
- Maven 3.9+
- PostgreSQL running locally
- OpenAI API key

## Configure
Set API key:

```bash
export OPENAI_API_KEY="your_api_key"
```

Update DB settings in:
- `src/main/resources/application.yml`

Default DB:
- URL: `jdbc:postgresql://localhost:5432/rss_feeder`
- user: `postgres`
- password: `postgres`

## Run

```bash
mvn spring-boot:run
```

## DB table
`src/main/resources/schema.sql` creates:
- `search_queries`

## Metrics for Grafana
Actuator endpoint:
- `http://localhost:8080/actuator/prometheus`

Typical setup:
1. Prometheus scrapes `/actuator/prometheus`.
2. Grafana reads from Prometheus datasource.

## Main code
- App startup runner: `src/main/java/com/example/rssfeeder/RssFeederApplication.java`
- Hardcoded text source: `src/main/java/com/example/rssfeeder/service/LongTextProvider.java`
- OpenAI call + keyword parsing: `src/main/java/com/example/rssfeeder/service/OpenAiKeywordService.java`
- SQL insert printing: `src/main/java/com/example/rssfeeder/service/KeywordSqlPrinter.java`
