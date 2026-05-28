package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.TextDocument;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class FileLoaderService {

    public Flux<TextDocument> loadFromFolder(String folderPath) {
        return Flux.empty();
    }
}
