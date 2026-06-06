package com.leandro.producthub.integration.job.model;

import com.leandro.producthub.integration.provider.model.ProviderType;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@Document("integration_job")
public class Job {

    @Id
    private String id;

    private String providerId;
    private IntegrationExecutionData executionData;
    private ProviderType type;
    private Boolean active;

    private Instant startedAt;
    private Instant finishedAt;
    private int recordsProcessed;
}
