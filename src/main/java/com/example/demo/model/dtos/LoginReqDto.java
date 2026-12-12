package com.example.demo.model.dtos;

import lombok.Data;

@Data
public class LoginReqDto {
    private String username;
    private String password;
}