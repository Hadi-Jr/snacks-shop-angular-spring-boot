package com.example.demo.model.dtos;

import java.util.Date;
import lombok.Data;

@Data
public class SignupReqDto {
    private String email;
    private String username;
    private String password;
    private String fullName;
    private Date dateOfBirth;


}
