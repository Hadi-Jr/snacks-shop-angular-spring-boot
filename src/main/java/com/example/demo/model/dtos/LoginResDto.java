package com.example.demo.model.dtos;

import com.example.demo.enums.UserRole;
import lombok.Data;

@Data
public class LoginResDto {
    private String token;
    private UserRole userRole;
    private Integer userId;
}