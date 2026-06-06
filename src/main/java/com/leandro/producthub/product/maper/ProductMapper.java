package com.leandro.producthub.product.maper;

import com.leandro.producthub.product.dto.ProductDTO;
import com.leandro.producthub.product.model.Product;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final ModelMapper modelMapper;

    private ProductDTO toProductDTO(Product product) {
        return modelMapper.map(product, ProductDTO.class);
    }

    public List<ProductDTO> toProductDTOList(List<Product> products) {
        return products.stream().map(this::toProductDTO).toList();
    }
}
