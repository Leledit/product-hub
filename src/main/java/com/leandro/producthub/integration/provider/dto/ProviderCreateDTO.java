package com.leandro.producthub.integration.provider.dto;

import com.leandro.producthub.integration.provider.model.ProviderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProviderCreateDTO {

    @NotBlank
    private String name;

    @NotNull
    private ProviderType type;

    private Boolean active;
}
