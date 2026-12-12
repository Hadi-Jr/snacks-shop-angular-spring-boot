package com.example.demo.repositories;


import com.example.demo.model.entities.Favorites;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoritesRepo extends JpaRepository<Favorites, Integer> {
    List<Favorites> findAllByUserId(Integer userId);

    Optional<Favorites> findByUserIdAndProductId(Integer userId, Integer productId);
}