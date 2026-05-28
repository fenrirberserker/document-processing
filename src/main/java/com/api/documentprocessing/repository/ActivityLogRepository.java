package com.api.documentprocessing.repository;

import com.api.documentprocessing.domain.ActivityLog;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ActivityLogRepository extends ReactiveMongoRepository<ActivityLog, String> {
}
