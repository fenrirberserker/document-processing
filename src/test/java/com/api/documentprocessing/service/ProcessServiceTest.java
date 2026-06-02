package com.api.documentprocessing.service;

import com.api.documentprocessing.config.enums.SystemState;
import com.api.documentprocessing.domain.Process;
import com.api.documentprocessing.domain.Process.Progress;
import com.api.documentprocessing.domain.Process.Results;
import com.api.documentprocessing.exceptions.ProcessAlreadyFinishedException;
import com.api.documentprocessing.exceptions.ProcessNotFoundException;
import com.api.documentprocessing.repository.LogRepository;
import com.api.documentprocessing.repository.ProcessRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProcessServiceTest {

    private FileService fileService;
    private ProcessRepository processRepository;
    private LogRepository logRepository;
    private ProcessService service;

    private static Process sample(String id, SystemState state) {
        return new Process(id, state, Progress.of(2, 0), Instant.parse("2026-01-01T00:00:00Z"), null, Results.empty());
    }

    @BeforeEach
    void setUp() {
        fileService = mock(FileService.class);
        processRepository = mock(ProcessRepository.class);
        logRepository = mock(LogRepository.class);
        service = new ProcessService(fileService, processRepository, logRepository);
        when(logRepository.save(any())).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    }

    @Test
    void statusReturnsProcessWhenFound() {
        Process p = sample("p1", SystemState.RUNNING);
        when(processRepository.findById("p1")).thenReturn(Mono.just(p));

        StepVerifier.create(service.status("p1"))
                .expectNext(p)
                .verifyComplete();
    }

    @Test
    void statusErrorsWhenProcessMissing() {
        when(processRepository.findById("missing")).thenReturn(Mono.empty());

        StepVerifier.create(service.status("missing"))
                .expectError(ProcessNotFoundException.class)
                .verify();
    }

    @Test
    void listReturnsAllProcesses() {
        Process a = sample("a", SystemState.RUNNING);
        Process b = sample("b", SystemState.COMPLETED);
        when(processRepository.findAll()).thenReturn(Flux.just(a, b));

        StepVerifier.create(service.list())
                .expectNext(a, b)
                .verifyComplete();
    }

    @Test
    void stopErrorsWhenProcessHasNoActiveSubscription() {
        Process p = sample("p1", SystemState.COMPLETED);
        when(processRepository.findById("p1")).thenReturn(Mono.just(p));

        StepVerifier.create(service.stop("p1"))
                .expectError(ProcessAlreadyFinishedException.class)
                .verify();
    }

    @Test
    void stopErrorsWhenProcessMissing() {
        when(processRepository.findById(eq("missing"))).thenReturn(Mono.empty());

        StepVerifier.create(service.stop("missing"))
                .expectError(ProcessNotFoundException.class)
                .verify();
    }
}
