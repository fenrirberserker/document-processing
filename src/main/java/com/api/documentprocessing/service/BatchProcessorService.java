package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.TextDocument;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class BatchProcessorService {

    public Flux<List<TextDocument>> intoBatches(Flux<TextDocument> documents, int batchSize) {
        return Flux.empty();
    }
}
