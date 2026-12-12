package com.example.demo.model.dtos;

import lombok.Data;

@Data
public class AdminCategoryDto {
    private String categoryName;
    private String categoryUrl;
    private Integer parentCategoryId;
}