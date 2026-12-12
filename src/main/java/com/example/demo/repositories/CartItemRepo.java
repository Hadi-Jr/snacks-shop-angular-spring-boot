package com.example.demo.repositories;

import com.example.demo.model.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepo extends JpaRepository<CartItem, Integer> {
    Optional<CartItem> findByCartIdAndProductIdAndVariationId(Integer cartId, Integer productId, Integer variationId);

    List<CartItem> findAllByCartId(Integer cartId);
    boolean existsByVariationIdAndCart_CartStatus(Integer id, com.example.demo.enums.CartStatus status);
}
