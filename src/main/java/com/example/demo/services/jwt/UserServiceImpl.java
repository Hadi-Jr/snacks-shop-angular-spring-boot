package com.example.demo.services.jwt;

import com.example.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepo userRepo;

    public UserServiceImpl() {
    }

    public UserDetailsService userDetailsService() {
        return username -> UserServiceImpl.this.userRepo.findFirstByUsername(username).orElseThrow(()
                -> new UsernameNotFoundException("User not found"));
    }
}