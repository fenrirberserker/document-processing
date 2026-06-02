package com.api.documentprocessing.repository;

import com.api.documentprocessing.domain.Process;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ProcessRepository extends ReactiveMongoRepository<Process, String> {
}
