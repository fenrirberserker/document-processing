package com.api.documentprocessing.controller;

import com.api.documentprocessing.config.enums.SystemState;
import com.api.documentprocessing.domain.Process;
import com.api.documentprocessing.domain.Process.Progress;
import com.api.documentprocessing.domain.Process.Results;
import com.api.documentprocessing.exceptions.ProcessAlreadyFinishedException;
import com.api.documentprocessing.exceptions.ProcessNotFoundException;
import com.api.documentprocessing.service.ProcessService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ProcessControllerTest {

    @Autowired
    private WebTestClient client;

    @MockitoBean
    private ProcessService service;

    private static Process sample(String id, SystemState state) {
        return new Process(id, state, Progress.of(2, 1), Instant.parse("2026-01-01T00:00:00Z"), null, Results.empty());
    }

    @Test
    void startReturnsAcceptedAndInitialProcess() {
        Process p = sample("p1", SystemState.RUNNING);
        when(service.start()).thenReturn(Mono.just(p));

        client.post().uri("/process/start").exchange()
                .expectStatus().isAccepted()
                .expectBody()
                .jsonPath("$.process_id").isEqualTo("p1")
                .jsonPath("$.status").isEqualTo("RUNNING");
    }

    @Test
    void stopReturnsUpdatedProcess() {
        Process p = sample("p1", SystemState.STOPPED);
        when(service.stop(eq("p1"))).thenReturn(Mono.just(p));

        client.post().uri("/process/stop/p1").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.process_id").isEqualTo("p1")
                .jsonPath("$.status").isEqualTo("STOPPED");
    }

    @Test
    void stopReturnsConflictWhenAlreadyFinished() {
        when(service.stop(eq("p1"))).thenReturn(Mono.error(new ProcessAlreadyFinishedException("p1")));

        client.post().uri("/process/stop/p1").exchange()
                .expectStatus().isEqualTo(409);
    }

    @Test
    void statusReturnsProcess() {
        Process p = sample("p1", SystemState.RUNNING);
        when(service.status(eq("p1"))).thenReturn(Mono.just(p));

        client.get().uri("/process/status/p1").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.process_id").isEqualTo("p1")
                .jsonPath("$.progress.total_files").isEqualTo(2)
                .jsonPath("$.progress.processed_files").isEqualTo(1);
    }

    @Test
    void statusReturnsNotFoundForMissingProcess() {
        when(service.status(eq("missing"))).thenReturn(Mono.error(new ProcessNotFoundException("missing")));

        client.get().uri("/process/status/missing").exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void resultsReturnsProcess() {
        Process p = sample("p1", SystemState.COMPLETED);
        when(service.status(eq("p1"))).thenReturn(Mono.just(p));

        client.get().uri("/process/results/p1").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.process_id").isEqualTo("p1")
                .jsonPath("$.status").isEqualTo("COMPLETED");
    }

    @Test
    void listReturnsAllProcesses() {
        when(service.list()).thenReturn(Flux.just(sample("p1", SystemState.RUNNING), sample("p2", SystemState.COMPLETED)));

        client.get().uri("/process/list").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].process_id").isEqualTo("p1")
                .jsonPath("$[1].process_id").isEqualTo("p2");
    }
}
