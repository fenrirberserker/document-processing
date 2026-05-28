package com.api.documentprocessing.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "analysis_results")
public record AnalysisResult(
        @Id String id,
        String processId,
        long totalWords,
        long totalLines,
        long totalCharacters,
        List<String> mostFrequentWords,
        List<String> filesProcessed,
        String summary,
        Instant createdAt
) {
}
