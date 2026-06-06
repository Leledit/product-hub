package com.leandro.producthub.integration.provider.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document("integration_provider")
public class Provider {
    @Id
    private String id;

    private String name;
    private ProviderType type;
    private Boolean active;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;
}
