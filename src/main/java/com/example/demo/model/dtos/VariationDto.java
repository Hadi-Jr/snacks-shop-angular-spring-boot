package com.example.demo.model.dtos;

import lombok.Data;

@Data
public class VariationDto {
    private Integer variationId;
    private String optionName;
    private String optionValue;
    private String variationCode;
    private Double variationPrice;


}