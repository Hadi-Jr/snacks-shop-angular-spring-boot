package com.example.demo.controllers.general;


import java.util.ArrayList;
import java.util.List;
import com.example.demo.model.dtos.CategoryDto;
import com.example.demo.services.general.GeneralCategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/general/categories")
public class GeneralCategoryController {
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralCategoryController.class);

    @Autowired
    private GeneralCategoryService categoryService;

    @GetMapping(path = "/main-categories")
    public List<CategoryDto> getMainCategories() {
        List<CategoryDto> mainCategories = new ArrayList();

        try {
            mainCategories = this.categoryService.getMainCategories();
        } catch (Exception e) {
            LOGGER.error("Error in getMainCategories", e);
        }

        return mainCategories;
    }

    @GetMapping(path = "/sub-categories")
    public List<CategoryDto> getSubCategories() {
        List<CategoryDto> subCategories = new ArrayList();

        try {
            subCategories = this.categoryService.getSubCategories();
        } catch (Exception e) {
            LOGGER.error("Error in getSubCategories", e);
        }

        return subCategories;
    }
}