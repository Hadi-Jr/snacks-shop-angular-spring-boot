package com.example.demo.controllers.general;


import com.example.demo.model.dtos.LoginReqDto;
import com.example.demo.model.dtos.LoginResDto;
import com.example.demo.model.dtos.SignupReqDto;
import com.example.demo.services.auth.AuthService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {
    private final Logger LOGGER = LogManager.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @PostMapping(path = "/signup")
    public ResponseEntity<?> signup(@RequestBody SignupReqDto signupData) {
        try {
            if (this.authService.hasAccount(signupData.getUsername())) {
                return new ResponseEntity("Username exists!", HttpStatus.NOT_ACCEPTABLE);
            } else {
                this.authService.createCustomer(signupData);
                this.LOGGER.info("User registered successfully");
                return new ResponseEntity(HttpStatus.CREATED);
            }
        } catch (IllegalArgumentException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(path = "/login")
    public ResponseEntity<?> login(@RequestBody LoginReqDto loginData) {
        try {
            LoginResDto loginResDto = this.authService.loginResDto(loginData);
            this.LOGGER.info("User logged in successfully");
            return ResponseEntity.ok(loginResDto);
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error");
        }
    }
}