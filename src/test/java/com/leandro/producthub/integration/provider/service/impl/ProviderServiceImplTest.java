package com.leandro.producthub.integration.provider.service.impl;

import com.leandro.producthub.integration.provider.dto.ProviderCreateDTO;
import com.leandro.producthub.integration.provider.dto.ProviderDTO;
import com.leandro.producthub.integration.provider.dto.ProviderUpdateDTO;
import com.leandro.producthub.integration.provider.mapper.ProviderMapper;
import com.leandro.producthub.integration.provider.model.Provider;
import com.leandro.producthub.integration.provider.model.ProviderType;
import com.leandro.producthub.integration.provider.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProviderServiceImplTest {

    @Mock
    private ProviderMapper providerMapper;

    @Mock
    private ProviderRepository providerRepository;

    private ProviderServiceImpl providerService;

    @BeforeEach
    void setUp() {
        providerService = new ProviderServiceImpl(providerMapper, providerRepository);
    }

    @Test
    void createProviderShouldSetCreatedAtAndReturnDto() {
        ProviderCreateDTO createDTO = new ProviderCreateDTO();
        createDTO.setName("Dummy API");
        createDTO.setType(ProviderType.API);

        Provider entity = new Provider();
        entity.setName("Dummy API");
        entity.setType(ProviderType.API);

        ProviderDTO expectedDto = new ProviderDTO();
        expectedDto.setId("provider-1");
        expectedDto.setName("Dummy API");
        expectedDto.setType(ProviderType.API);

        when(providerMapper.toEntity(createDTO)).thenReturn(entity);
        when(providerRepository.save(any(Provider.class))).thenReturn(entity);
        when(providerMapper.toDto(entity)).thenReturn(expectedDto);

        ProviderDTO created = providerService.createProvider(createDTO);

        ArgumentCaptor<Provider> providerCaptor = ArgumentCaptor.forClass(Provider.class);
        verify(providerRepository).save(providerCaptor.capture());

        assertNotNull(providerCaptor.getValue().getCreatedAt());
        assertEquals("Dummy API", created.getName());
        assertEquals(ProviderType.API, created.getType());
    }

    @Test
    void deleteProviderShouldSoftDeleteBySettingDeletedAt() {
        Provider provider = new Provider();
        provider.setId("6a218468744a652f39ed1250");

        when(providerRepository.findByIdAndDeletedAtNull("6a218468744a652f39ed1250")).thenReturn(Optional.of(provider));

        providerService.deleteProvider("6a218468744a652f39ed1250");

        ArgumentCaptor<Provider> providerCaptor = ArgumentCaptor.forClass(Provider.class);
        verify(providerRepository).save(providerCaptor.capture());

        Instant deletedAt = providerCaptor.getValue().getDeletedAt();
        assertNotNull(deletedAt);
    }

    @Test
    void getAllProvidersShouldReturnOnlyMappedActiveProviders() {
        Provider provider = new Provider();
        provider.setId("provider-1");
        provider.setName("Provider One");

        ProviderDTO dto = new ProviderDTO();
        dto.setId("provider-1");
        dto.setName("Provider One");

        when(providerRepository.findAllByDeletedAtNull()).thenReturn(List.of(provider));
        when(providerMapper.toDtos(List.of(provider))).thenReturn(List.of(dto));

        List<ProviderDTO> allProviders = providerService.getAllProviders();

        assertEquals(1, allProviders.size());
        assertEquals("provider-1", allProviders.get(0).getId());
        assertEquals("Provider One", allProviders.get(0).getName());
    }

    @Test
    void updateProviderShouldApplyPatchAndUpdateTimestamp() {
        Provider existing = new Provider();
        existing.setId("provider-2");
        existing.setName("Old Name");

        ProviderUpdateDTO updateDTO = new ProviderUpdateDTO();
        updateDTO.setName("New Name");
        updateDTO.setActive(Boolean.TRUE);

        ProviderDTO updatedDTO = new ProviderDTO();
        updatedDTO.setId("provider-2");
        updatedDTO.setName("New Name");
        updatedDTO.setActive(Boolean.TRUE);

        when(providerRepository.findByIdAndDeletedAtNull("provider-2")).thenReturn(Optional.of(existing));
        when(providerMapper.toDto(existing)).thenReturn(updatedDTO);

        ProviderDTO response = providerService.updateProvider("provider-2", updateDTO);

        verify(providerMapper).updatEntity(updateDTO, existing);
        verify(providerRepository).save(existing);
        assertNotNull(existing.getUpdatedAt());
        assertEquals("provider-2", response.getId());
        assertEquals("New Name", response.getName());
        assertEquals(Boolean.TRUE, response.getActive());
    }
}

