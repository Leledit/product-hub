package com.leandro.producthub.integration.provider.controller;

import com.leandro.producthub.integration.provider.dto.ProviderCreateDTO;
import com.leandro.producthub.integration.provider.dto.ProviderDTO;
import com.leandro.producthub.integration.provider.dto.ProviderUpdateDTO;
import com.leandro.producthub.integration.provider.service.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/provider")
public class ProviderController {

    private final ProviderService providerService;

    @PostMapping(produces= MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProviderDTO> createProvider (@RequestBody @Valid ProviderCreateDTO providerCreateDTO) {

        ProviderDTO provider = providerService.createProvider(providerCreateDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(provider);
    }

    @GetMapping(produces= MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ProviderDTO>> getAllProviders() {
        List<ProviderDTO> providers = providerService.getAllProviders();
        return ResponseEntity.status(HttpStatus.OK).body(providers);
    }

    @DeleteMapping(value = "/{id}", produces= MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteProvider (@PathVariable String id) {
        providerService.deleteProvider(id);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PatchMapping(value = "/{id}", produces= MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProviderDTO> updateProvider (@PathVariable String id,
                                                       @RequestBody ProviderUpdateDTO providerUpdateDTO) {

        ProviderDTO updatedProvider = providerService.updateProvider(id, providerUpdateDTO);
        return ResponseEntity.status(HttpStatus.OK).body(updatedProvider);
    }
}
