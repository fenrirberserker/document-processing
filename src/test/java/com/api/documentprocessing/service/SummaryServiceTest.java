package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.Process.Results;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class SummaryServiceTest {

    @Test
    void mergeAggregatesWordsLinesAndFiles(@TempDir Path tmp) throws IOException {
        Path a = Files.writeString(tmp.resolve("a.txt"), "hello world\nhello again");
        Path b = Files.writeString(tmp.resolve("b.txt"), "world peace");

        SummaryService service = new SummaryService(5);

        StepVerifier.create(service.merge(a)).verifyComplete();
        StepVerifier.create(service.merge(b)).verifyComplete();

        Results results = service.toSummary();
        assertThat(results.totalWords()).isEqualTo(6);
        assertThat(results.totalLines()).isEqualTo(3);
        assertThat(results.filesProcessed()).containsExactlyInAnyOrder("a.txt", "b.txt");
        assertThat(results.mostFrequentWords()).containsExactlyInAnyOrder("hello", "world", "again", "peace");
        assertThat(results.mostFrequentWords().subList(0, 2)).containsExactlyInAnyOrder("hello", "world");
    }

    @Test
    void mostFrequentWordsRespectsFrequencyCap(@TempDir Path tmp) throws IOException {
        Path file = Files.writeString(tmp.resolve("f.txt"),
                "a a a b b c d e");

        SummaryService service = new SummaryService(2);
        StepVerifier.create(service.merge(file)).verifyComplete();

        Results results = service.toSummary();
        assertThat(results.mostFrequentWords()).hasSize(2).containsExactly("a", "b");
    }

    @Test
    void blankFileIsStillCountedAsProcessed(@TempDir Path tmp) throws IOException {
        Path file = Files.writeString(tmp.resolve("empty.txt"), "   \n  ");

        SummaryService service = new SummaryService(5);
        StepVerifier.create(service.merge(file)).verifyComplete();

        Results results = service.toSummary();
        assertThat(results.filesProcessed()).containsExactly("empty.txt");
        assertThat(results.totalWords()).isZero();
        assertThat(results.totalLines()).isZero();
        assertThat(results.mostFrequentWords()).isEmpty();
    }
}
