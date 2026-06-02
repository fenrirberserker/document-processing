package com.api.documentprocessing.service;

import com.api.documentprocessing.domain.Process.Results;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SummaryService {

    private final int frequencyCap;
    private long totalWords, totalLines;
    private final List<String> files = new ArrayList<>();
    private final Map<String, Long> wordCounts = new HashMap<>();

    public SummaryService(int frequencyCap) {
        this.frequencyCap = frequencyCap;
    }

    public Mono<Void> merge(Path path) {
        return Mono.fromCallable(() -> {
            String fileName = path.getFileName().toString();
            String content = Files.readString(path);//converts the file content to a String
            synchronized (this) {//handling concurrency
                files.add(fileName);
                if (content.isBlank()) return null;
                totalWords += content.split("\\s+").length;//split words by space
                totalLines += content.lines().count();
                Arrays.stream(content.toLowerCase().split("[^\\p{L}']+"))//ensures consistency regardless of case
                        .filter(token -> !token.isBlank())
                        .forEach(word -> wordCounts.merge(word, 1L, Long::sum));//accumulates in the per word map, increasing by 1 every match
            }
            return null;
        });
    }

    public synchronized Results toSummary() {
        List<String> mostFrequentWords = wordCounts.entrySet().stream()//extracts the (K,V) pairs from the map
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())//specifies a comparator by value and then reverses from + to -
                .limit(frequencyCap)//limits the num of values, defined in the yml
                .map(Map.Entry::getKey).toList();//finally returns the K corresponding to the value
        return new Results(totalWords, totalLines, mostFrequentWords, List.copyOf(files));
    }
}
