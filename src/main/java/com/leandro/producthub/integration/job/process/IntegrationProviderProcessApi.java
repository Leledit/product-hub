package com.leandro.producthub.integration.job.process;

import com.leandro.producthub.common.web.RestClient;
import com.leandro.producthub.integration.job.dto.DummyJsonProductResponse;
import com.leandro.producthub.integration.job.dto.DummyJsonProductsResponse;
import com.leandro.producthub.integration.job.dto.IntegrationProviderProcess;
import com.leandro.producthub.integration.job.model.ApiExecutionData;
import com.leandro.producthub.integration.job.model.IntegrationExecutionData;
import com.leandro.producthub.integration.provider.model.ProviderType;
import com.leandro.producthub.product.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class IntegrationProviderProcessApi implements IntegrationProviderProcess {

    private static final String PRODUCTS_URL = "https://dummyjson.com/products";
    private final RestClient restClient;

    @Override
    public ProviderType getProviderType() {
        return ProviderType.API;
    }

    @Override
    public List<Product> processProduct(IntegrationExecutionData executionData, String providerId) {

        ApiExecutionData data = (ApiExecutionData) executionData;

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(
                data.getToken()
        );

        DummyJsonProductsResponse response =
                restClient.getEntity(
                        PRODUCTS_URL,
                        DummyJsonProductsResponse.class,
                        headers
                );

        return response.products()
                .stream()
                .map(product -> toProduct(product, providerId))
                .toList();
    }

    private Product toProduct(DummyJsonProductResponse response, String providerId) {

        return Product.builder()
                .providerId(providerId)
                .code(String.valueOf(response.id()))
                .name(response.title())
                .description(response.description())
                .price(response.price())
                .build();
    }
}