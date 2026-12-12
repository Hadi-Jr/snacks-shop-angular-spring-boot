package com.example.demo.repositories;


import com.example.demo.enums.UserRole;
import com.example.demo.model.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Integer> {
    Optional<User> findFirstByUsername(String username);

    Optional<User> findByUserRole(UserRole userRole);
    long countByUserRole(UserRole role);
}
