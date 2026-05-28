package com.api.documentprocessing.controller;

import com.api.documentprocessing.domain.ProcessResponse;
import com.api.documentprocessing.domain.StartProcessRequest;
import com.api.documentprocessing.service.ProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/process")
@RequiredArgsConstructor
public class ProcessController {

    private final ProcessService processService;

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<ProcessResponse> start(@RequestBody StartProcessRequest request) {
        return processService.start(request);
    }

    @PostMapping("/stop/{processId}")
    public Mono<ProcessResponse> stop(@PathVariable String processId) {
        return processService.stop(processId);
    }

    @GetMapping("/status/{processId}")
    public Mono<ProcessResponse> status(@PathVariable String processId) {
        return processService.status(processId);
    }

    @GetMapping("/list")
    public Flux<ProcessResponse> list() {
        return processService.list();
    }

    @GetMapping("/results/{processId}")
    public Mono<ProcessResponse> results(@PathVariable String processId) {
        return processService.results(processId);
    }
}
