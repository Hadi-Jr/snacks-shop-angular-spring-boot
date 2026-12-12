package com.example.demo.controllers.general;

import java.util.ArrayList;
import java.util.List;
import com.example.demo.model.dtos.ProductDetailsDto;
import com.example.demo.model.dtos.ProductDto;
import com.example.demo.services.general.GeneralCategoryService;
import com.example.demo.services.general.GeneralProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/general/products")
public class GeneralProductsController {
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralProductsController.class);

    @Autowired
    private GeneralCategoryService generalCategoryService;
    @Autowired
    private GeneralProductService generalProductService;

    @GetMapping(path = "/all-products")
    public List<ProductDto> getAllProducts() {
        LOGGER.info("Getting all products...");
        List<ProductDto> productDtos = new ArrayList();

        try {
            productDtos = this.generalProductService.getAllProducts();
        } catch (Exception e) {
            LOGGER.error("Error in getAllProducts()", e);
        }

        return productDtos;
    }

    @GetMapping(path = "/category-products/{categoryId}")
    public List<ProductDto> getCategoryProducts(@PathVariable Integer categoryId) {
        LOGGER.info("Getting category products...");
        List<ProductDto> productDtos = new ArrayList();

        try {
            productDtos = this.generalProductService.getCategoryProducts(categoryId);
        } catch (Exception e) {
            LOGGER.error("Error in getCategoryProducts()", e);
        }

        return productDtos;
    }

    @GetMapping(path = "/product-details/{productId}")
    public ProductDetailsDto getProductDetails(@PathVariable Integer productId) {
        LOGGER.info("Getting product details...");
        ProductDetailsDto productDetailsDto = new ProductDetailsDto();

        try {
            productDetailsDto = this.generalProductService.getProductDetails(productId);
        } catch (Exception e) {
            LOGGER.error("Error in getProductDetails()", e);
        }

        return productDetailsDto;
    }
}