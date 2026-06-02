package com.api.documentprocessing.domain;

import com.api.documentprocessing.config.enums.SystemState;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "processes")
public record Process(
        @Id String processId,
        SystemState status,
        Progress progress,
        Instant startedAt,
        Instant estimatedCompletion,
        Results results
) {
    public Process status(SystemState newStatus, Instant estimatedCompletion) {
        return new Process(processId, newStatus, progress, startedAt, estimatedCompletion, results);
    }

    public record Progress(
            int totalFiles,
            int processedFiles,
            int percentage
    ) {
        public static Progress of(int totalFiles, int processedFiles) {
            int current = totalFiles == 0 ? 0 : (int) (100L * processedFiles / totalFiles);
            return new Progress(totalFiles, processedFiles, current);
        }
    }

    public record Results(
            long totalWords,
            long totalLines,
            List<String> mostFrequentWords,
            List<String> filesProcessed
    ) {
        public static Results empty() {
            return new Results(0, 0, List.of(), List.of());
        }
    }
}
