package com.leandro.producthub.product.service;

import com.leandro.producthub.product.dto.ProductDTO;
import com.leandro.producthub.product.model.Product;

import java.util.List;

public interface ProductService {

    void massiveSave(List<Product> products);

    List<ProductDTO> getAllProduct();
}
