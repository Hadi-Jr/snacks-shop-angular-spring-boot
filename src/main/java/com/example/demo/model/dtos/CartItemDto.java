package com.example.demo.model.dtos;

import lombok.Data;

@Data
public class CartItemDto {
    private Integer cartItemId;
    private Integer productId;
    private byte[] returnedImage;
    private String productName;
    private Double price;
    private Double promo;
    private int orderVolume;
    private int stock;
    private String brand;
    private String variationValue;
}