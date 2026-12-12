package com.example.demo.model.dtos;

import lombok.Data;

@Data
public class ProductDto {
    private Integer id;
    private String productName;
    private String brand;
    private Boolean featured;
    private String categoryName;
    private int quantity;
    private Double price;
    private Double promo;
    private String sku;
    private ProductImageDto mainImage;
    private boolean hasPacks;
    private boolean unavailable;
}
