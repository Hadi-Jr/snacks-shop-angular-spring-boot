package com.example.demo.model.dtos;

import java.util.List;

import com.example.demo.enums.ProductStatus;
import lombok.Data;

@Data
public class AdminProductDto {
    private Integer id;
    private String productName;
    private String shortDescription;
    private String longDescription;
    private String brand;
    private Boolean featured;
    private String sku;
    private ProductStatus status;
    private int quantity;
    private Double price;
    private Double promo;
    private Integer categoryId;
    private List<VariationDto> variations;
    private List<AdminProductImageDto> images;
}