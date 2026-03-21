package com.ecommerce.flipkartclone.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private String brand;
    private BigDecimal price;
    private Integer stockQuantity;
    private Double rating;
    private String imageUrl;

    // getters and setters
}
