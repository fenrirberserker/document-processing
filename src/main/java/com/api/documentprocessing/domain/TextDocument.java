package com.api.documentprocessing.domain;

public record TextDocument(
        String id,
        String name,
        String content
) {
}
