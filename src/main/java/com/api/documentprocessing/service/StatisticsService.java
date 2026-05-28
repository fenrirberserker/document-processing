package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.TextDocument;
import com.api.documentprocessing.domain.DocumentStatistics;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class StatisticsService {

    public Mono<DocumentStatistics> compute(TextDocument document) {
        return Mono.empty();
    }
}
