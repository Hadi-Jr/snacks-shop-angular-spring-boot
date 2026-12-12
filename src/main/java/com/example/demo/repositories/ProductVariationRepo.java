package com.example.demo.repositories;


import com.example.demo.model.entities.ProductVariation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductVariationRepo extends JpaRepository<ProductVariation, Integer> {
    List<ProductVariation> findByProductId(int productId);

    ProductVariation findByVariationCode(String variationCode);
    @org.springframework.data.jpa.repository.Query("select distinct v.productId from ProductVariation v where v.productId is not null")
    java.util.Set<Integer> packedProductIds();
}
