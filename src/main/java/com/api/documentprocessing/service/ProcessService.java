package com.api.documentprocessing.service;

import com.api.documentprocessing.config.enums.SystemState;
import com.api.documentprocessing.domain.ActivityLog;
import com.api.documentprocessing.domain.Process;
import com.api.documentprocessing.domain.Process.Progress;
import com.api.documentprocessing.domain.Process.Results;
import com.api.documentprocessing.exceptions.ProcessAlreadyFinishedException;
import com.api.documentprocessing.exceptions.ProcessNotFoundException;
import com.api.documentprocessing.repository.LogRepository;
import com.api.documentprocessing.repository.ProcessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessService {

    private final FileService fileService;
    private final ProcessRepository processRepository;
    private final LogRepository logRepository;

    @Value("${config.file.path}")
    private String folderPath;

    @Value("${config.summary.freq-cap}")
    private int frequencyCap;

    private final Scheduler scheduler = Schedulers.fromExecutorService(Executors.newVirtualThreadPerTaskExecutor());//Virtual threads are more lightweight than regular threads
    private final Map<String, Disposable> jobs = new ConcurrentHashMap<>(); //Map of subscriptions to processes
    private final Map<String, AtomicReference<SystemState>> states = new ConcurrentHashMap<>();

//    Initializes the process response object with default values  anda launches the process
    public Mono<Process> start() {
        String processId = UUID.randomUUID().toString();
        Instant now = Instant.now();
        return fileService.ingest(folderPath)
                .collectList()
                .flatMap(files -> {//lambda per file

                    Process initial = new Process(processId, SystemState.RUNNING, Progress.of(files.size(), 0), now, null, Results.empty());//initializes process with defaults
                    states.put(processId, new AtomicReference<>(SystemState.RUNNING));
                    SummaryService summary = new SummaryService(frequencyCap);

                    return processRepository.save(initial)
                            .then(log(processId, "Process started with " + files.size() + " files"))
                            .thenReturn(files)
                            .doOnNext(paths -> {
                                Disposable subscription = Flux.fromIterable(paths)//subscribe to all file paths
                                        .flatMap(path -> summary.merge(path)//uses an accumulator to hold the aggregated results
                                                .then(persist(processId, summary, now))
                                                .subscribeOn(scheduler))
                                        .then(complete(processId))//happy path
                                        .onErrorResume(error -> fail(processId, error))//unhappy path
                                        .subscribe(null,error -> log.error("Pipeline error for {}", processId, error), () -> log.info("Pipeline finished for {}", processId));//listens the event
                                jobs.put(processId, subscription);
                            });
                })
                .then(processRepository.findById(processId).switchIfEmpty(Mono.error(new ProcessNotFoundException(processId))));
    }

    //Disposes the process from the map of running jobs
    public Mono<Process> stop(String processId) {
        return processRepository.findById(processId).switchIfEmpty(Mono.error(new ProcessNotFoundException(processId)))//searches the process by id, if not found, throws an error
                .flatMap(process -> {
                    Disposable subscription = jobs.remove(processId);
                    if (subscription == null) return Mono.error(new ProcessAlreadyFinishedException(processId));
                    subscription.dispose();
                    states.get(processId).set(SystemState.STOPPED);
                    return processRepository.save(process.status(SystemState.STOPPED, process.estimatedCompletion()));
                })
                .then(log(processId, "Process stopped"))
                .then(processRepository.findById(processId).switchIfEmpty(Mono.error(new ProcessNotFoundException(processId))));
    }

    public Mono<Process> status(String processId) { return processRepository.findById(processId).switchIfEmpty(Mono.error(new ProcessNotFoundException(processId))); }
    public Flux<Process> list() { return processRepository.findAll(); }

    private Mono<Void> persist(String processId, SummaryService summary, Instant startedAt) {
        return processRepository.findById(processId).flatMap(process -> {
            int totalFiles = process.progress().totalFiles();
            Results results = summary.toSummary();
            int processedFiles = results.filesProcessed().size();
            Process processData = new Process(process.processId(), states.get(processId).get(),
                    Progress.of(totalFiles, processedFiles), startedAt,
                    estimatedCompletion(startedAt, processedFiles, totalFiles), results);
            return processRepository.save(processData).thenReturn(processedFiles);
        }).flatMap(processedFiles -> log(processId, "Progress persisted, processed=" + processedFiles)).then();
    }

    private Mono<Void> complete(String processId) {
        return Mono.defer(() -> {
            states.get(processId).set(SystemState.COMPLETED);
            return processRepository.findById(processId)
                    .flatMap(process -> processRepository.save(process.status(SystemState.COMPLETED, Instant.now())))
                    .then(log(processId, "Process completed"))
                    .doFinally(signal -> jobs.remove(processId)).then();
        });
    }

    private Mono<Void> fail(String processId, Throwable throwable) {
        return Mono.defer(() -> {
            log.warn("Process {} failed: {}", processId, throwable.getMessage());
            states.get(processId).set(SystemState.FAILED);
            return processRepository.findById(processId)
                    .flatMap(process -> processRepository.save(process.status(SystemState.FAILED, null)))
                    .then(log(processId, "Process failed: " + throwable.getMessage()))
                    .doFinally(signal -> jobs.remove(processId)).then();
        });
    }

    private Mono<ActivityLog> log(String processId, String message) {
        return logRepository.save(new ActivityLog(UUID.randomUUID().toString(), processId, message, Instant.now()));
    }

    private static Instant estimatedCompletion(Instant startedAt, int processedFiles, int totalFiles) {
        if (processedFiles <= 0 || totalFiles <= 0) return null;
        long elapsedMillis = Duration.between(startedAt, Instant.now()).toMillis();
        if (elapsedMillis <= 0) return null;
        long remainingMillis = Math.max(0, elapsedMillis * totalFiles / processedFiles - elapsedMillis);
        return Instant.now().plusMillis(remainingMillis);
    }
}
