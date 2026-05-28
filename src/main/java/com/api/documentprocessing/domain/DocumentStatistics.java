package com.api.documentprocessing.domain;

public record DocumentStatistics(
        long wordCount,
        long lineCount,
        long characterCount
) {
}
