package com.api.documentprocessing.repository;

import com.api.documentprocessing.domain.AnalysisResult;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface AnalysisResultRepository extends ReactiveMongoRepository<AnalysisResult, String> {
}
