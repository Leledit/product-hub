package com.leandro.producthub.product.service.impl;

import com.leandro.producthub.product.dto.ProductDTO;
import com.leandro.producthub.product.maper.ProductMapper;
import com.leandro.producthub.product.model.Product;
import com.leandro.producthub.product.repository.ProductRepository;
import com.leandro.producthub.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductRepository productRepository;

    @Override
    public void massiveSave(List<Product> products) {
        productRepository.saveAll(products);
    }

    @Override
    public List<ProductDTO> getAllProduct() {
        List<Product>  products = productRepository.findAllByDeletedAtIsNull();
        return productMapper.toProductDTOList(products);
    }
}
