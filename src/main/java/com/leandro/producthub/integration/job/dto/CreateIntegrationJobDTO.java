package com.leandro.producthub.integration.job.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateIntegrationJobDTO {
    String providerId;
    Map<String, String> parameters;
}
