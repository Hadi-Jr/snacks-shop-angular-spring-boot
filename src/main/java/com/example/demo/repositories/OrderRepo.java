package com.example.demo.repositories;


import com.example.demo.model.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepo extends JpaRepository<Order, Integer> {
    Optional<Order> findByCartId(Integer cartId);

    List<Order> findAllByUserId(Integer userId);

    List<Order> findAllBySessionId(String sessionId);

    Optional<Order> findByOrderNumber(String orderNumber);
    interface SalesRow {
        java.sql.Timestamp getOrderDate();
        Double getTotalAmount();
        com.example.demo.enums.OrderStatus getOrderStatus();
    }

    List<SalesRow> findAllProjectedBy();
}
