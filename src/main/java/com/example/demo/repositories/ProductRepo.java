package com.example.demo.repositories;


import com.example.demo.model.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepo extends JpaRepository<Product, Integer> {
    Optional<Product> findBySku(String sku);

    List<Product> findAllByCategoryId(Integer categoryId);
    boolean existsByCategoryId(Integer id);
    List<Product> findByCategoryIdIn(java.util.Set<Integer> ids);
    boolean existsBySkuIgnoreCase(String sku);
}
