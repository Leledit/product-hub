package com.leandro.producthub.integration.job.dto;

import java.math.BigDecimal;

public record DummyJsonProductResponse(
        Long id,
        String title,
        String description,
        BigDecimal price

) {}
