package com.example.demo.services.general;


import com.example.demo.model.dtos.CategoryDto;
import com.example.demo.model.entities.Category;
import com.example.demo.repositories.CategoryRepo;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GeneralCategoryService {
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralCategoryService.class);
    @Autowired
    private CategoryRepo categoryRepo;

    public List<CategoryDto> getMainCategories() {
        List<CategoryDto> mainCategories = new ArrayList();

        try {
            for(Category filteredCategory : this.categoryRepo.findAll().stream().filter((category)
                    -> category.getParentCategory() == null).toList()) {
                CategoryDto categoryDto = new CategoryDto();
                categoryDto.setCategoryId(filteredCategory.getCategoryId());
                categoryDto.setCategoryName(filteredCategory.getCategoryName());
                categoryDto.setCategoryUrl(filteredCategory.getCategoryUrl());
                categoryDto.setParentCategoryId(null);
                mainCategories.add(categoryDto);
            }
        } catch (Exception e) {
            LOGGER.error("Error getting main categories", e);
        }

        return mainCategories;
    }

    public List<CategoryDto> getSubCategories() {
        List<CategoryDto> subCategories = new ArrayList();

        try {
            for(Category c : this.categoryRepo.findAll().stream().filter((category)
                    -> category.getParentCategory() != null).toList()) {
                CategoryDto dto = new CategoryDto();
                dto.setCategoryId(c.getCategoryId());
                dto.setCategoryName(c.getCategoryName());
                dto.setCategoryUrl(c.getCategoryUrl());
                if (c.getParentCategory() != null) {
                    dto.setParentCategoryId(c.getParentCategory().getCategoryId());
                }

                subCategories.add(dto);
            }
        } catch (Exception e) {
            LOGGER.error("Error getting sub categories", e);
        }

        return subCategories;
    }
}
