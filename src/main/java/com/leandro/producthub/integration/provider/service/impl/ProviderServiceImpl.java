package com.leandro.producthub.integration.provider.service.impl;

import com.leandro.producthub.common.exception.ErrorCode;
import com.leandro.producthub.common.exception.NotFoundException;
import com.leandro.producthub.integration.provider.dto.ProviderCreateDTO;
import com.leandro.producthub.integration.provider.dto.ProviderDTO;
import com.leandro.producthub.integration.provider.dto.ProviderUpdateDTO;
import com.leandro.producthub.integration.provider.mapper.ProviderMapper;
import com.leandro.producthub.integration.provider.model.Provider;
import com.leandro.producthub.integration.provider.repository.ProviderRepository;
import com.leandro.producthub.integration.provider.service.ProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProviderServiceImpl implements ProviderService {

    private final ProviderMapper providerMapper;
    private final ProviderRepository providerRepository;

    @Override
    public ProviderDTO createProvider(ProviderCreateDTO providerCreateDTO) {

        Provider provider = providerMapper.toEntity(providerCreateDTO);
        provider.setCreatedAt(Instant.now());

        Provider savedProvider = providerRepository.save(provider);

        return providerMapper.toDto(savedProvider);
    }

    @Override
    public List<ProviderDTO> getAllProviders() {
        List<Provider> providers = providerRepository.findAllByDeletedAtNull();
        return providerMapper.toDtos(providers);
    }

    @Override
    public void deleteProvider(String providerId) {
        Provider provider = getProviderById(providerId);

        provider.setDeletedAt(Instant.now());
        providerRepository.save(provider);
    }

    @Override
    public ProviderDTO updateProvider(String providerId, ProviderUpdateDTO providerUpdateDTO) {
        Provider provider = getProviderById(providerId);

        providerMapper.updatEntity(providerUpdateDTO, provider);

        provider.setUpdatedAt(Instant.now());
        providerRepository.save(provider);

        return providerMapper.toDto(provider);
    }

    @Override
    public ProviderDTO getProvider(String providerId) {
        return providerMapper.toDto(getProviderById(providerId));
    }

    private Provider getProviderById(String providerId) {
        return providerRepository.findByIdAndDeletedAtNull(providerId).orElseThrow(() -> new NotFoundException(ErrorCode.PROVIDER_NOT_FOUND));
    }
}