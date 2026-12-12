package com.example.demo.services.admin;

import com.example.demo.model.dtos.AdminCategoryDto;
import com.example.demo.model.entities.Category;
import com.example.demo.repositories.CategoryRepo;
import com.example.demo.repositories.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class AdminCategoryService {
    @Autowired private CategoryRepo categories;
    @Autowired private ProductRepo products;

    private Category category(Integer id) {
        return categories.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    public void deleteCategory(Integer id) {
        Category category = category(id);
        if (categories.existsByParentCategory_CategoryId(id) || products.existsByCategoryId(id))
            throw new ResponseStatusException(CONFLICT, "Move products and subcategories before deleting this category");
        categories.delete(category);
    }

    public void addCategory(AdminCategoryDto dto) { save(new Category(), dto); }

    public void editCategory(Integer id, AdminCategoryDto dto) { save(category(id), dto); }

    private void save(Category category, AdminCategoryDto dto) {
        if (dto.getCategoryName() == null || dto.getCategoryName().isBlank())
            throw new ResponseStatusException(BAD_REQUEST, "Category name is required");
        Integer parentId = dto.getParentCategoryId();
        Category parent = parentId == null ? null : category(parentId);
        for (Category ancestor = parent; ancestor != null; ancestor = ancestor.getParentCategory()) {
            if (ancestor.getCategoryId().equals(category.getCategoryId()))
                throw new ResponseStatusException(CONFLICT, "A category cannot be its own ancestor");
        }
        category.setCategoryName(dto.getCategoryName().trim());
        category.setCategoryUrl(dto.getCategoryUrl() == null ? "" : dto.getCategoryUrl().trim());
        category.setParentCategory(parent);
        categories.save(category);
    }

    public AdminCategoryDto getCategory(Integer id) {
        Category category = category(id);
        AdminCategoryDto dto = new AdminCategoryDto();
        dto.setCategoryName(category.getCategoryName());
        dto.setCategoryUrl(category.getCategoryUrl());
        if (category.getParentCategory() != null) dto.setParentCategoryId(category.getParentCategory().getCategoryId());
        return dto;
    }
}
