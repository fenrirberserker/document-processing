package com.api.documentprocessing.domain;

public record Progress(
        int totalFiles,
        int processedFiles,
        int percentage
) {
}
