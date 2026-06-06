package com.leandro.producthub.integration.provider.service;

import com.leandro.producthub.integration.provider.dto.ProviderCreateDTO;
import com.leandro.producthub.integration.provider.dto.ProviderDTO;
import com.leandro.producthub.integration.provider.dto.ProviderUpdateDTO;
import jakarta.validation.Valid;

import java.util.List;

public interface ProviderService {
    ProviderDTO createProvider(@Valid ProviderCreateDTO providerCreateDTO);

    List<ProviderDTO> getAllProviders();

    void deleteProvider(String providerId);

    ProviderDTO updateProvider(String providerId,  ProviderUpdateDTO providerUpdateDTO);

    ProviderDTO getProvider(String providerId);
}
