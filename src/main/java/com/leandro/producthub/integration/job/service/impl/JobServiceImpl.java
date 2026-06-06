package com.leandro.producthub.integration.job.service.impl;

import com.leandro.producthub.common.dto.FilePayload;
import com.leandro.producthub.common.exception.ErrorCode;
import com.leandro.producthub.common.exception.NotFoundException;
import com.leandro.producthub.common.util.FileUtils;
import com.leandro.producthub.integration.job.dto.CreateIntegrationJobDTO;
import com.leandro.producthub.integration.job.dto.IntegrationProviderProcess;
import com.leandro.producthub.integration.job.messaging.JobMessageConfig;
import com.leandro.producthub.integration.job.messaging.JobMessageDTO;
import com.leandro.producthub.integration.job.model.ApiExecutionData;
import com.leandro.producthub.integration.job.model.IntegrationExecutionData;
import com.leandro.producthub.integration.job.model.Job;
import com.leandro.producthub.integration.job.model.SpreadsheetExecutionData;
import com.leandro.producthub.integration.job.repository.JobRepository;
import com.leandro.producthub.integration.job.service.JobService;
import com.leandro.producthub.integration.provider.dto.ProviderDTO;
import com.leandro.producthub.integration.provider.model.ProviderType;
import com.leandro.producthub.integration.provider.service.ProviderService;
import com.leandro.producthub.product.model.Product;
import com.leandro.producthub.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ProviderService providerService;
    private final ProductService productService;
    private final List<IntegrationProviderProcess> integrationProviderProcesses;

    @Override
    public void create(CreateIntegrationJobDTO createIntegrationJobDTO, FilePayload filePayload) {
        ProviderDTO provider = providerService.getProvider(createIntegrationJobDTO.getProviderId());

        IntegrationExecutionData executionData = getIntegrationExecutionData(createIntegrationJobDTO, filePayload, provider);

        Job job = Job.builder()
                .providerId(createIntegrationJobDTO.getProviderId())
                .type(provider.getType())
                .executionData(executionData)
                .active(true)
                .build();
        jobRepository.save(job);

        rabbitTemplate.convertAndSend(
                JobMessageConfig.EXCHANGE_NAME,
                JobMessageConfig.ROUTING_KEY,
                new JobMessageDTO(job.getId())
        );
    }

    @Override
    public int processJob(String jobId) {
        Job job = getJobById(jobId);

        IntegrationProviderProcess integrationProviderProcess = getIntegrationProviderProcess(job.getType());
        List<Product> products = integrationProviderProcess.processProduct(job.getExecutionData(),  job.getProviderId());

        productService.massiveSave(products);

        return products.size();
    }

    @Override
    public void update(Instant startedAt, Instant finishedAt, int recordsProcessed, String jobId) {
        Job job = getJobById(jobId);
        job.setStartedAt(startedAt);
        job.setFinishedAt(finishedAt);
        job.setRecordsProcessed(recordsProcessed);
        job.setActive(false);
        jobRepository.save(job);
    }

    private static IntegrationExecutionData getIntegrationExecutionData(CreateIntegrationJobDTO createIntegrationJobDTO, FilePayload filePayload, ProviderDTO provider) {
        if (provider.getType().equals(ProviderType.API)){

            if (createIntegrationJobDTO.getParameters() == null){
                throw new NotFoundException(ErrorCode.PARAMETERS_NOT_FOUND);
            }

            String token = createIntegrationJobDTO.getParameters().get("token");

            if (token == null || token.isEmpty()){
                throw new NotFoundException(ErrorCode.TOKEN_NOT_FOUND);
            }

            return ApiExecutionData.builder()
                    .token(token)
                    .build();
        } else{

            if (filePayload == null){
                throw new NotFoundException(ErrorCode.FILE_NOT_FOUND);
            }

            try {
                Path filePath = FileUtils.saveFile(filePayload);
                return SpreadsheetExecutionData.builder()
                        .filePath(String.valueOf(filePath))
                        .build();
            }catch (IOException e){
                throw new RuntimeException("Error saving file", e);
            }
        }
    }

    private Job getJobById(String jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.JOB_NOT_FOUND));
    }

    private IntegrationProviderProcess getIntegrationProviderProcess(ProviderType providerType){
        return integrationProviderProcesses.stream()
                .filter(process -> process.getProviderType().equals(providerType))
                .findFirst()
                .orElseThrow(() -> new NotFoundException(ErrorCode.INTEGRATION_PROVIDER_PROCESS_NOT_FOUND));
    }
}
