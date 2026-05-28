package com.api.documentprocessing.domain;

import com.api.documentprocessing.config.enums.SystemState;

import java.time.Instant;

public record ProcessResponse(
        String processId,
        SystemState status,
        Progress progress,
        Instant startedAt,
        Instant estimatedCompletion,
        ProcessResults results
) {
}
