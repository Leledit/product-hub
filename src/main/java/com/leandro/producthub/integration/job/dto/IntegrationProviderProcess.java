package com.leandro.producthub.integration.job.dto;

import com.leandro.producthub.integration.job.model.IntegrationExecutionData;
import com.leandro.producthub.integration.provider.model.ProviderType;
import com.leandro.producthub.product.model.Product;

import java.util.List;

public interface IntegrationProviderProcess {

    ProviderType getProviderType();

    List<Product> processProduct(IntegrationExecutionData executionData, String providerId);
}
