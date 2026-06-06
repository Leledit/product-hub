package com.leandro.producthub.integration.job.service;

import com.leandro.producthub.common.dto.FilePayload;
import com.leandro.producthub.integration.job.dto.CreateIntegrationJobDTO;

import java.time.Instant;

public interface JobService {
    void create(CreateIntegrationJobDTO createIntegrationJobDTO, FilePayload filePayload);

    int processJob(String jobId);

    void update(Instant startedAt, Instant finishedAt, int recordsProcessed, String jobId);
}
