package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.ProcessResponse;
import com.api.documentprocessing.domain.StartProcessRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProcessService {

    Mono<ProcessResponse> start(StartProcessRequest request);

    Mono<ProcessResponse> stop(String processId);

    Mono<ProcessResponse> status(String processId);

    Flux<ProcessResponse> list();

    Mono<ProcessResponse> results(String processId);
}
