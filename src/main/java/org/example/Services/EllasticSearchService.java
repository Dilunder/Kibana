package org.example.Services;

import lombok.extern.slf4j.Slf4j;
import org.example.module.LogEvent;
import org.example.module.LogRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class EllasticSearchService {
    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 500;

    private final ElasticsearchOperations elasticsearchOperations;

    public EllasticSearchService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public LogEvent save(LogRequest request) {
        LogEvent event = new LogEvent(
                null,
                normalizeLevel(request.getLevel()),
                request.getMessage(),
                valueOrDefault(request.getService(), "application"),
                valueOrDefault(request.getLogger(), "manual"),
                request.getTimestamp() == null ? Instant.now() : request.getTimestamp(),
                request.getMetadata()
        );

        LogEvent saved = elasticsearchOperations.save(event);
        log.info("Saved log event {} with level {}", saved.getId(), saved.getLevel());
        return saved;
    }

    public Optional<LogEvent> findById(String id) {
        return Optional.ofNullable(elasticsearchOperations.get(id, LogEvent.class));
    }

    public List<LogEvent> findAll(Integer limit) {
        int pageSize = normalizeLimit(limit);
        Query query = CriteriaQuery.builder(new Criteria())
                .withPageable(PageRequest.of(0, pageSize))
                .build();

        return elasticsearchOperations.search(query, LogEvent.class)
                .stream()
                .map(SearchHit::getContent)
                .toList();
    }

    private String normalizeLevel(String level) {
        if (level == null || level.isBlank()) {
            return "INFO";
        }
        return level.trim().toUpperCase();
    }

    private String valueOrDefault(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value.trim();
    }

    private int normalizeLimit(Integer limit) {
        if (limit == null) {
            return DEFAULT_LIMIT;
        }
        return Math.min(Math.max(limit, 1), MAX_LIMIT);
    }
}
