package com.leandro.producthub.integration.job.dto;

import java.util.List;

public record DummyJsonProductsResponse(
        List<DummyJsonProductResponse> products,
        Integer total,
        Integer skip,
        Integer limit
) { }