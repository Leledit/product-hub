package com.leandro.producthub.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    PROVIDER_NOT_FOUND("PROVIDER_NOT_FOUND", "Provider not found"),
    TOKEN_NOT_FOUND("TOKEN_NOT_FOUND", "Token not found"),
    FILE_NOT_FOUND("FILE_NOT_FOUND", "File not found"),
    INTEGRATION_PROVIDER_PROCESS_NOT_FOUND("INTEGRATION_PROVIDER_PROCESS_NOT_FOUND", "Integration provider process not found"),
    JOB_NOT_FOUND("JOB_NOT_FOUND", "Job not found"),
    PARAMETERS_NOT_FOUND("PARAMETERS_NOT_FOUND", "Parameters not found"),

    VALIDATION_ERROR("VALIDATION_ERROR", "Request validation failed"),
    INTERNAL_ERROR("INTERNAL_ERROR", "An unexpected error occurred. Please contact support.");

    private final String code;
    private final String message;
}

