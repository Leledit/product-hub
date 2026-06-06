package com.leandro.producthub.integration.job.repository;

import com.leandro.producthub.integration.job.model.Job;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface JobRepository  extends MongoRepository<Job, String> {
}
