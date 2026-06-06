package com.leandro.producthub.integration.job.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SpreadsheetExecutionData implements IntegrationExecutionData{
    private String filePath;
}
