package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.TextDocument;
import com.api.documentprocessing.domain.WordFrequency;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class WordFrequencyService {

    public Flux<WordFrequency> topWords(TextDocument document, int limit) {
        return Flux.empty();
    }
}
