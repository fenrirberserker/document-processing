package com.api.documentprocessing.repository;

import com.api.documentprocessing.domain.ProcessEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ProcessRepository extends ReactiveMongoRepository<ProcessEntity, String> {
}
