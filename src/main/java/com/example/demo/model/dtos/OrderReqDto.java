package com.example.demo.model.dtos;

import lombok.Data;

@Data
public class OrderReqDto {
    private Integer cartId;
    private String email;
    private String name;
    private String street;
    private String city;
    private String state;
    private String zip;
    private String country;
    private String phone;
}