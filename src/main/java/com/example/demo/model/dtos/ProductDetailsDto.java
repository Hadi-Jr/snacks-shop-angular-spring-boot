package com.example.demo.model.dtos;

import java.util.List;

import com.example.demo.enums.ProductStatus;
import lombok.Data;

@Data
public class ProductDetailsDto {
    private Integer productId;
    private String productName;
    private String shortDescription;
    private String longDescription;
    private String brand;
    private Boolean featured;
    private String sku;
    private ProductStatus status;
    private Integer categoryId;
    private int quantity;
    private Double price;
    private Double promo;
    private List<ProductImageDto> images;
    private List<VariationDto> variations;
}