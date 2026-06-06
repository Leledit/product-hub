package com.leandro.producthub.integration.provider.dto;

import com.leandro.producthub.integration.provider.model.ProviderType;
import lombok.Data;

@Data
public class ProviderDTO {
    private String id;
    private String name;
    private ProviderType type;
    private Boolean active;
}
