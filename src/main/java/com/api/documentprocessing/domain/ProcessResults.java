package com.api.documentprocessing.domain;

import java.util.List;

public record ProcessResults(
        long totalWords,
        long totalLines,
        List<String> mostFrequentWords,
        List<String> filesProcessed
) {
}
