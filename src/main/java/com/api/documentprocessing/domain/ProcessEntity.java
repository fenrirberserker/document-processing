package com.api.documentprocessing.domain;

import com.api.documentprocessing.config.enums.SystemState;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "processes")
public record ProcessEntity(
        @Id String id,
        SystemState state,
        String folderPath,
        int batchSize,
        int totalFiles,
        int processedFiles,
        Instant startedAt,
        Instant updatedAt,
        Instant estimatedCompletion
) {
}
