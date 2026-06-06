package com.leandro.producthub.common.dto;

public record FilePayload(
        String fileName,
        String extension,
        long size,
        byte[] content
) {}
