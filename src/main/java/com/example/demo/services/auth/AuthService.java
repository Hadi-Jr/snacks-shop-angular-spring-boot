package com.example.demo.services.auth;

import com.example.demo.enums.UserRole;
import com.example.demo.model.dtos.LoginReqDto;
import com.example.demo.model.dtos.LoginResDto;
import com.example.demo.model.dtos.SignupReqDto;
import com.example.demo.model.entities.User;
import com.example.demo.repositories.UserRepo;
import com.example.demo.util.JwtUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;

    @Value("${admin.username}")
    private String adminUsername;
    @Value("${admin.password}")
    private String adminPassword;

    @PostConstruct
    public void createAdminAccount() {
        if (this.adminPassword.isBlank()) {
            return;
        }

        User admin = this.userRepo.findFirstByUsername(this.adminUsername).orElseGet(User::new);
        if (admin.getUserId() != null && admin.getUserRole() != UserRole.ADMIN) {
            throw new IllegalStateException("The configured admin username belongs to a customer");
        }
        if (admin.getPassword() != null && this.passwordEncoder.matches(this.adminPassword, admin.getPassword())) {
            return;
        }

        admin.setUsername(this.adminUsername);
        admin.setUserRole(UserRole.ADMIN);
        admin.setPassword(this.passwordEncoder.encode(this.adminPassword));
        this.userRepo.save(admin);
    }

    public void createCustomer(SignupReqDto signupForm) {
        User user = new User();
        user.setEmail(signupForm.getEmail());
        user.setPassword(this.passwordEncoder.encode(signupForm.getPassword()));
        user.setFullName(signupForm.getFullName());
        user.setUsername(signupForm.getUsername());
        user.setUserRole(UserRole.CUSTOMER);
        user.setDateOfBirth(signupForm.getDateOfBirth());
        this.userRepo.save(user);
    }

    public LoginResDto loginResDto(LoginReqDto loginReqDto) {
        Authentication authentication = this.authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginReqDto.getUsername(), loginReqDto.getPassword()));
        User user = (User) authentication.getPrincipal();

        LoginResDto loginResDto = new LoginResDto();
        loginResDto.setToken(this.jwtUtil.generateToken(user));
        loginResDto.setUserId(user.getUserId());
        loginResDto.setUserRole(user.getUserRole());
        return loginResDto;
    }

    public Boolean hasAccount(String username) {
        return this.userRepo.findFirstByUsername(username).isPresent();
    }
}
