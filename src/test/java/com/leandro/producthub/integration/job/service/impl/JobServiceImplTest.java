package com.leandro.producthub.integration.job.service.impl;

import com.leandro.producthub.common.exception.NotFoundException;
import com.leandro.producthub.integration.job.dto.CreateIntegrationJobDTO;
import com.leandro.producthub.integration.job.dto.IntegrationProviderProcess;
import com.leandro.producthub.integration.job.messaging.JobMessageConfig;
import com.leandro.producthub.integration.job.model.ApiExecutionData;
import com.leandro.producthub.integration.job.model.Job;
import com.leandro.producthub.integration.provider.dto.ProviderDTO;
import com.leandro.producthub.integration.provider.model.ProviderType;
import com.leandro.producthub.integration.provider.service.ProviderService;
import com.leandro.producthub.integration.job.repository.JobRepository;
import com.leandro.producthub.product.model.Product;
import com.leandro.producthub.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private ProviderService providerService;

    @Mock
    private ProductService productService;

    @Mock
    private IntegrationProviderProcess integrationProviderProcess;

    private JobServiceImpl jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobServiceImpl(
                jobRepository,
                rabbitTemplate,
                providerService,
                productService,
                List.of(integrationProviderProcess)
        );
    }

    @Test
    void createWhenProviderIsApiShouldSaveAndPublishMessage() {
        CreateIntegrationJobDTO dto = new CreateIntegrationJobDTO();
        dto.setProviderId("provider-api");
        dto.setParameters(Map.of("token", "token-123"));

        ProviderDTO providerDTO = new ProviderDTO();
        providerDTO.setType(ProviderType.API);

        when(providerService.getProvider("provider-api")).thenReturn(providerDTO);
        when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> {
            Job job = invocation.getArgument(0);
            job.setId("job-123");
            return job;
        });

        jobService.create(dto, null);

        ArgumentCaptor<Job> jobCaptor = ArgumentCaptor.forClass(Job.class);
        verify(jobRepository).save(jobCaptor.capture());

        Job savedJob = jobCaptor.getValue();
        assertEquals("provider-api", savedJob.getProviderId());
        assertEquals(ProviderType.API, savedJob.getType());
        assertNotNull(savedJob.getExecutionData());
        assertInstanceOf(ApiExecutionData.class, savedJob.getExecutionData());
        assertEquals("token-123", ((ApiExecutionData) savedJob.getExecutionData()).getToken());

        verify(rabbitTemplate).convertAndSend(
                eq(JobMessageConfig.EXCHANGE_NAME),
                eq(JobMessageConfig.ROUTING_KEY),
                Optional.ofNullable(any())
        );
    }

    @Test
    void createWhenProviderIsCsvAndFileIsMissingShouldThrowNotFound() {
        CreateIntegrationJobDTO dto = new CreateIntegrationJobDTO();
        dto.setProviderId("provider-csv");

        ProviderDTO providerDTO = new ProviderDTO();
        providerDTO.setType(ProviderType.CSV);

        when(providerService.getProvider("provider-csv")).thenReturn(providerDTO);

        assertThrows(NotFoundException.class, () -> jobService.create(dto, null));

        verify(jobRepository, never()).save(any());
        verify(rabbitTemplate, never()).convertAndSend(Optional.ofNullable(any()), any(), any());
    }

    @Test
    void processJobShouldRouteByProviderTypeAndSaveProducts() {
        Job job = Job.builder()
                .id("job-1")
                .providerId("provider-api")
                .type(ProviderType.API)
                .executionData(ApiExecutionData.builder().token("token-abc").build())
                .build();

        Product product = Product.builder()
                .code("1")
                .name("Product A")
                .description("Description")
                .price(BigDecimal.TEN)
                .providerId("provider-api")
                .build();

        when(jobRepository.findById("job-1")).thenReturn(Optional.of(job));
        when(integrationProviderProcess.getProviderType()).thenReturn(ProviderType.API);
        when(integrationProviderProcess.processProduct(any(), eq("provider-api"))).thenReturn(List.of(product));

        jobService.processJob("job-1");

        verify(integrationProviderProcess).processProduct(job.getExecutionData(), "provider-api");
        verify(productService).massiveSave(List.of(product));
    }
}

