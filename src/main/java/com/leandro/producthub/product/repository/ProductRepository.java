package com.leandro.producthub.product.repository;

import com.leandro.producthub.product.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product,String> {

    List<Product> findAllByDeletedAtIsNull();
}
