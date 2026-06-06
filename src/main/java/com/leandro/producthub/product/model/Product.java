package com.leandro.producthub.product.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("product")
public class Product {

    @Id
    private String id;
    private String code;
    private String name;
    private String description;
    private BigDecimal price;
    private String providerId;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;
}
