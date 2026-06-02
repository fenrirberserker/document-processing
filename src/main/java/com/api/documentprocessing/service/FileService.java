package com.api.documentprocessing.service;

import com.api.documentprocessing.exceptions.FolderNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

@Service
public class FileService {

    //read all the files in the folder
    public Flux<Path> ingest(String folderPath) {
        return Mono.fromCallable(() -> {
            Path folder = Paths.get(folderPath);
            if (!Files.isDirectory(folder)) throw new FolderNotFoundException(folderPath);
            try (Stream<Path> stream = Files.list(folder)) {//blocking call, autoclosable handles teh stream.close
                return stream.toList();
            }
        })
        .subscribeOn(
                Schedulers.boundedElastic())//making the call non blocking
                .flatMapMany(Flux::fromIterable);
    }
}
