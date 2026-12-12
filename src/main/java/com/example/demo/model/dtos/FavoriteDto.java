package com.example.demo.model.dtos;

import lombok.Data;
@Data
public class FavoriteDto {
    private Integer id;
    private ProductDto favoriteProduct;
}