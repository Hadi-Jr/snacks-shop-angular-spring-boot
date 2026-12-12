package com.example.demo.model.dtos;

import lombok.Data;

@Data
public class CategoryDto {
    private Integer categoryId;
    private String categoryUrl;
    private String categoryName;
    private Integer parentCategoryId;
}