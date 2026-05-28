package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.ProcessResponse;
import com.api.documentprocessing.domain.StartProcessRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ProcessServiceImpl implements ProcessService {

    @Override
    public Mono<ProcessResponse> start(StartProcessRequest request) {
        return Mono.empty();
    }

    @Override
    public Mono<ProcessResponse> stop(String processId) {
        return Mono.empty();
    }

    @Override
    public Mono<ProcessResponse> status(String processId) {
        return Mono.empty();
    }

    @Override
    public Flux<ProcessResponse> list() {
        return Flux.empty();
    }

    @Override
    public Mono<ProcessResponse> results(String processId) {
        return Mono.empty();
    }
}
