package com.api.documentprocessing.service;

import com.api.documentprocessing.exceptions.FolderNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

class FileServiceTest {

    private final FileService service = new FileService();

    @Test
    void ingestReturnsAllFilesInFolder(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("a.txt"), "x");
        Files.writeString(tmp.resolve("b.txt"), "y");

        StepVerifier.create(service.ingest(tmp.toString()))
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    void ingestEmitsErrorWhenFolderMissing() {
        StepVerifier.create(service.ingest("definitely-not-a-real-folder"))
                .expectError(FolderNotFoundException.class)
                .verify();
    }
}
