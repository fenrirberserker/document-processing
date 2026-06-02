package com.api.documentprocessing.controller;

import com.api.documentprocessing.domain.Process;
import com.api.documentprocessing.service.ProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/process")
@RequiredArgsConstructor
public class ProcessController {

    private final ProcessService service;

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<Process> start() {
        return service.start();
    }

    @PostMapping("/stop/{processId}")
    public Mono<Process> stop(@PathVariable String processId) {
        return service.stop(processId);
    }

    @GetMapping("/status/{processId}")
    public Mono<Process> status(@PathVariable String processId) {
        return service.status(processId);
    }

    @GetMapping("/list")
    public Flux<Process> list() {
        return service.list();
    }

    @GetMapping("/results/{processId}")
    public Mono<Process> results(@PathVariable String processId) {
        return service.status(processId);
    }
}
