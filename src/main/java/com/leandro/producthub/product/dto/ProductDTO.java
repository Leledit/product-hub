package com.leandro.producthub.product.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDTO {
    private String id;
    private String code;
    private String name;
    private String description;
    private BigDecimal price;
    private String providerId;
}
