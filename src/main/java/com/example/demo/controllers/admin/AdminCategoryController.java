package com.example.demo.controllers.admin;

import com.example.demo.model.dtos.AdminCategoryDto;
import com.example.demo.services.admin.AdminCategoryService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/admin/category")
public class AdminCategoryController {
    private final Logger LOGGER = LogManager.getLogger(AdminCategoryController.class);

    @Autowired
    private AdminCategoryService adminCategoryService;

    @PostMapping(path = "/add-category")
    public void addCategory(@RequestBody AdminCategoryDto categoryDto) {
        this.adminCategoryService.addCategory(categoryDto);
    }

    @GetMapping(path = "/get-category/{id}")
    public AdminCategoryDto getCategory(@PathVariable Integer id) {
        return this.adminCategoryService.getCategory(id);
    }

    @PostMapping(path = "/update-category/{id}")
    public void updateCategory(@PathVariable Integer id, @RequestBody AdminCategoryDto categoryDto) {
        this.adminCategoryService.editCategory(id, categoryDto);
    }

    @DeleteMapping(path = "/delete-category/{id}")
    public void deleteCategory(@PathVariable Integer id) {
        this.adminCategoryService.deleteCategory(id);
    }
}