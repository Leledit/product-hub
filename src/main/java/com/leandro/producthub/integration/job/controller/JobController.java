package com.leandro.producthub.integration.job.controller;

import com.leandro.producthub.common.dto.FilePayload;
import com.leandro.producthub.common.util.FileUtils;
import com.leandro.producthub.integration.job.dto.CreateIntegrationJobDTO;
import com.leandro.producthub.integration.job.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/job")
public class JobController {

    private final JobService jobService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> createJob(@RequestPart CreateIntegrationJobDTO createIntegrationJobDTO,
                                          @RequestPart(required = false) MultipartFile file) {

        FilePayload filePayload = null;
        if (file != null && !file.isEmpty()) {
            filePayload = FileUtils.extractFileData(file);
        }

        jobService.create(createIntegrationJobDTO, filePayload);
        return ResponseEntity.accepted().build();
    }
}