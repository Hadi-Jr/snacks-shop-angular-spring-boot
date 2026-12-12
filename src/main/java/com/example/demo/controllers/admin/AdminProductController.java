package com.example.demo.controllers.admin;


import java.util.ArrayList;
import java.util.List;
import com.example.demo.model.dtos.AdminProductDto;
import com.example.demo.model.dtos.ProductDto;
import com.example.demo.services.admin.AdminProductService;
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
@RequestMapping(path = "/admin/products")
public class AdminProductController {

    private final Logger LOGGER = LogManager.getLogger(AdminProductService.class);

    @Autowired
    private AdminProductService adminProductService;

    @DeleteMapping(
            path = {"/delete-product/{productId}"}
    )
    public void deleteProduct(@PathVariable Integer productId) {
        this.adminProductService.deleteProduct(productId);
    }

    @PostMapping(path = "/add-product")
    public void addProduct(@RequestBody AdminProductDto adminProductDto) {
        this.adminProductService.addProduct(adminProductDto);
    }

    @PostMapping(path = "/update-product")
    public void updateProduct(@RequestBody AdminProductDto adminProductDto) {
        this.adminProductService.updateProduct(adminProductDto);
    }

    @GetMapping(path = "/get-product-by-sku/{sku}")
    public ProductDto getProductBySku(@PathVariable String sku) {
        ProductDto productDto = new ProductDto();

        try {
            productDto = this.adminProductService.getProductBySku(sku);
        } catch (Exception e) {
            this.LOGGER.error("Error retrieving product by sku", e);
        }

        return productDto;
    }

    @GetMapping(path = "/all-products")
    public List<ProductDto> getAllProducts() {
        List<ProductDto> products = new ArrayList();

        try {
            products = this.adminProductService.getAllProducts();
        } catch (Exception e) {
            this.LOGGER.error("Error getting all products", e);
        }

        return products;
    }

    @GetMapping(path = "/total-product")
    public int getTotalProducts() {
        int totalProducts = 0;

        try {
            totalProducts = this.adminProductService.getTotalProducts();
        } catch (Exception e) {
            this.LOGGER.error("Error while getting total products", e);
        }

        return totalProducts;
    }

    @DeleteMapping("/{id}/images/{imageId}")
    public void removeImage(@PathVariable int id, @PathVariable int imageId) {
        adminProductService.removeImage(id, imageId);
    }
}
