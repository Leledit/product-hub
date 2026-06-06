package com.leandro.producthub.integration.job.process;

import com.leandro.producthub.common.web.RestClient;
import com.leandro.producthub.integration.job.dto.DummyJsonProductResponse;
import com.leandro.producthub.integration.job.dto.DummyJsonProductsResponse;
import com.leandro.producthub.integration.job.model.ApiExecutionData;
import com.leandro.producthub.product.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IntegrationProviderProcessApiTest {

    @Mock
    private RestClient restClient;

    @Test
    void processProductShouldCallProviderAndMapToInternalProducts() {
        IntegrationProviderProcessApi processApi = new IntegrationProviderProcessApi(restClient);

        ApiExecutionData executionData = ApiExecutionData.builder()
                .token("my-token")
                .build();

        DummyJsonProductsResponse response = new DummyJsonProductsResponse(
                List.of(new DummyJsonProductResponse(101L, "Notebook", "Notebook 16GB", new BigDecimal("7999.90"))),
                1,
                0,
                1
        );

        when(restClient.getEntity(any(), eq(DummyJsonProductsResponse.class), any(HttpHeaders.class)))
                .thenReturn(response);

        List<Product> products = processApi.processProduct(executionData, "provider-api");

        ArgumentCaptor<HttpHeaders> headersCaptor = ArgumentCaptor.forClass(HttpHeaders.class);
        verify(restClient).getEntity(eq("https://dummyjson.com/products"), eq(DummyJsonProductsResponse.class), headersCaptor.capture());

        String authHeader = headersCaptor.getValue().getFirst(HttpHeaders.AUTHORIZATION);
        assertTrue(authHeader != null && authHeader.startsWith("Bearer "));
        assertEquals("Bearer my-token", authHeader);

        assertEquals(1, products.size());
        Product mappedProduct = products.get(0);
        assertEquals("101", mappedProduct.getCode());
        assertEquals("Notebook", mappedProduct.getName());
        assertEquals("Notebook 16GB", mappedProduct.getDescription());
        assertEquals(new BigDecimal("7999.90"), mappedProduct.getPrice());
        assertEquals("provider-api", mappedProduct.getProviderId());
    }
}


