package com.example.demo.repositories;


import com.example.demo.enums.CartStatus;
import com.example.demo.model.entities.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepo extends JpaRepository<Cart, Integer> {
    Optional<Cart> findBySessionIdAndCartStatus(String sessionId, CartStatus cartStatus);

    Optional<Cart> findByUserIdAndCartStatus(int userId, CartStatus cartStatus);

    List<Cart> findAllBySessionId(String sessionId);

    Optional<Cart> findBySessionId(String sessionId);
}
