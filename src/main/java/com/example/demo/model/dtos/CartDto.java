package com.example.demo.model.dtos;

import lombok.Data;

import java.util.List;

@Data
public class CartDto {
    private Integer cartId;
    private Double totalAmount;
    private List<CartItemDto> cartItems;
}