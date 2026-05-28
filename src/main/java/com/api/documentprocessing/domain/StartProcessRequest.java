package com.api.documentprocessing.domain;

public record StartProcessRequest(
        String folderPath,
        Integer batchSize
) {
}
