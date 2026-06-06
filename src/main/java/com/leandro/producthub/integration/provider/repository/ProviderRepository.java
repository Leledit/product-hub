package com.leandro.producthub.integration.provider.repository;

import com.leandro.producthub.integration.provider.model.Provider;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProviderRepository extends MongoRepository<Provider, String> {

    List<Provider> findAllByDeletedAtNull();

    Optional<Provider> findByIdAndDeletedAtNull(String id);
}
