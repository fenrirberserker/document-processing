package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.TextDocument;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class SummaryService {

    public Mono<String> summarize(TextDocument document) {
        return Mono.empty();
    }
}
