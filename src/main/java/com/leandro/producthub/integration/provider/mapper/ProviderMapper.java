package com.leandro.producthub.integration.provider.mapper;

import com.leandro.producthub.common.util.UpdateUtils;
import com.leandro.producthub.integration.provider.dto.ProviderCreateDTO;
import com.leandro.producthub.integration.provider.dto.ProviderDTO;
import com.leandro.producthub.integration.provider.dto.ProviderUpdateDTO;
import com.leandro.producthub.integration.provider.model.Provider;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProviderMapper {

    private final ModelMapper modelMapper;

    public ProviderDTO toDto(Provider provider) {
        return modelMapper.map(provider, ProviderDTO.class);
    }

    public Provider toEntity(ProviderCreateDTO providerCreateDTO) {
        return modelMapper.map(providerCreateDTO, Provider.class);
    }

    public List<ProviderDTO> toDtos(List<Provider> providers) {
        return providers.stream().map(this::toDto).toList();
    }

    public void updatEntity(ProviderUpdateDTO providerUpdateDTO, Provider provider) {
        UpdateUtils.setIfNotNull(providerUpdateDTO.getName(), provider::setName);
        UpdateUtils.setIfNotNull(providerUpdateDTO.getActive(), provider::setActive);
    }
}
