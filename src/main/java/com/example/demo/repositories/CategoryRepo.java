package com.example.demo.repositories;


import com.example.demo.model.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepo extends JpaRepository<Category, Integer> {
    boolean existsByParentCategory_CategoryId(Integer id);
}
