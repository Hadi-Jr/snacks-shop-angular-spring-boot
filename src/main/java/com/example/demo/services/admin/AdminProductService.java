package com.example.demo.services.admin;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
import com.example.demo.repositories.CategoryRepo;
import com.example.demo.repositories.CartItemRepo;
import com.example.demo.enums.CartStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

import com.example.demo.model.dtos.*;
import com.example.demo.model.entities.Product;
import com.example.demo.model.entities.ProductImage;
import com.example.demo.model.entities.ProductVariation;
import com.example.demo.repositories.ProductImageRepo;
import com.example.demo.repositories.ProductRepo;
import com.example.demo.repositories.ProductVariationRepo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminProductService {
    private final Logger LOGGER = LogManager.getLogger(AdminProductService.class);
    @Autowired
    private ProductRepo productRepo;
    @Autowired
    private ProductImageRepo productImageRepo;
    @Autowired
    private ProductVariationRepo productVariationRepo;

    public ProductDto getProductBySku(String sku) {
        Optional<Product> product = this.productRepo.findBySku(sku);
        ProductDto productDto = new ProductDto();

        try {
            productDto.setId((product.get()).getId());
            productDto.setSku((product.get()).getSku());
            productDto.setProductName((product.get()).getProductName());
            productDto.setBrand((product.get()).getBrand());
            productDto.setQuantity((product.get()).getQuantity());
            productDto.setPrice((product.get()).getPrice());
            productDto.setPromo((product.get()).getPromo());
            List<ProductImage> productImages = this.productImageRepo.findByProductId((product.get()).getId());
            if (!productImages.isEmpty()) {
                ProductImage firstImage = productImages.get(0);
                ProductImageDto mainImage = new ProductImageDto();
                mainImage.setImage(firstImage.getImage());
                productDto.setMainImage(mainImage);
            }
        } catch (Exception e) {
            this.LOGGER.error("Error getting product by sku", e);
        }

        return productDto;
    }

    @Autowired private CategoryRepo categories;
    @Autowired private CartItemRepo cartItems;

    @Transactional
    public void updateProduct(AdminProductDto dto) {
        if (dto.getId() == null || blank(dto.getProductName()) || blank(dto.getSku()) || dto.getStatus() == null ||
                !validPrice(dto.getPrice()) || dto.getQuantity() < 0 ||
                (dto.getPromo() != null && (!validPrice(dto.getPromo()) || dto.getPromo() > dto.getPrice())) ||
                dto.getCategoryId() == null || !categories.existsById(dto.getCategoryId()))
            throw new ResponseStatusException(BAD_REQUEST, "Check the name, SKU, category, price and stock");
        Product product = productRepo.findById(dto.getId()).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        if (!dto.getSku().trim().equalsIgnoreCase(product.getSku()) && productRepo.existsBySkuIgnoreCase(dto.getSku().trim()))
            throw new ResponseStatusException(CONFLICT, "SKU already in use");
        if (dto.getFeatured() != null) product.setFeatured(dto.getFeatured());
        product.setProductName(dto.getProductName().trim());
        product.setSku(dto.getSku().trim());
        product.setBrand(dto.getBrand());
        product.setPrice(dto.getPrice());
        product.setPromo(dto.getPromo());
        product.setOnDiscount(dto.getPromo() != null && dto.getPromo() > 0);
        product.setQuantity(dto.getQuantity());
        product.setStatus(dto.getStatus());
        product.setCategoryId(dto.getCategoryId());
        product.setShortDescription(dto.getShortDescription());
        product.setLongDescription(dto.getLongDescription());

        if (dto.getVariations() != null) updateVariations(product.getId(), dto.getVariations());
        if (dto.getImages() != null) {
            for (AdminProductImageDto upload : dto.getImages()) {
                ProductImage image = new ProductImage();
                image.setProductId(product.getId());
                try {
                    image.setImage(Base64.getDecoder().decode(upload.getImage()));
                } catch (IllegalArgumentException ex) {
                    throw new ResponseStatusException(BAD_REQUEST, "Invalid image");
                }
                productImageRepo.save(image);
            }
        }
    }

    private boolean blank(String text) { return text == null || text.isBlank(); }

    private boolean validPrice(Double amount) {
        return amount != null && Double.isFinite(amount) && amount >= 0;
    }

    private void updateVariations(Integer productId, List<VariationDto> requested) {
        List<ProductVariation> existing = productVariationRepo.findByProductId(productId);
        Set<Integer> retained = new HashSet<>();
        Set<String> codes = new HashSet<>();
        for (VariationDto dto : requested) {
            if (blank(dto.getVariationCode()) || blank(dto.getOptionName()) || blank(dto.getOptionValue()) ||
                    !validPrice(dto.getVariationPrice()) || !codes.add(dto.getVariationCode().trim()))
                throw new ResponseStatusException(BAD_REQUEST, "Check the pack details and use distinct codes");
            Integer id = dto.getVariationId();
            ProductVariation pack = id == null ? new ProductVariation() : existing.stream()
                    .filter(v -> id.equals(v.getVariationId())).findFirst()
                    .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Pack does not belong to this product"));
            if (id != null && !retained.add(id)) throw new ResponseStatusException(BAD_REQUEST, "Duplicate pack");
            String code = dto.getVariationCode().trim();
            ProductVariation owner = productVariationRepo.findByVariationCode(code);
            if (owner != null && !owner.getVariationId().equals(id))
                throw new ResponseStatusException(CONFLICT, "Pack code already in use");
            pack.setProductId(productId);
            pack.setVariationCode(code);
            pack.setVariationPrice(dto.getVariationPrice());
            pack.setOptionName(dto.getOptionName().trim());
            pack.setOptionValue(dto.getOptionValue().trim());
            productVariationRepo.save(pack);
        }
        for (ProductVariation pack : existing) {
            if (!retained.contains(pack.getVariationId())) {
                if (cartItems.existsByVariationIdAndCart_CartStatus(pack.getVariationId(), CartStatus.ACTIVE))
                    throw new ResponseStatusException(CONFLICT, "A shopper has this pack in an active cart");
                productVariationRepo.delete(pack);
            }
        }
    }

    @Transactional
    public void addProduct(AdminProductDto dto) {
        Product product = new Product();
        product.setCreatedDate(LocalDateTime.now());
        dto.setId(productRepo.save(product).getId());
        updateProduct(dto);
    }

    public int getTotalProducts() {
        int totalProducts = 0;

        try {
            totalProducts = this.productRepo.findAll().size();
        } catch (Exception e) {
            this.LOGGER.error("Error while getting total products", e);
        }

        return totalProducts;
    }

    public List<ProductDto> getAllProducts() {
        List<ProductDto> products = new ArrayList();

        try {
            for(Product product : this.productRepo.findAll()) {
                ProductDto productDto = new ProductDto();
                productDto.setId(product.getId());
                productDto.setProductName(product.getProductName());
                productDto.setBrand(product.getBrand());
                productDto.setQuantity(product.getQuantity());
                productDto.setPrice(product.getPrice());
                productDto.setPromo(product.getPromo());
                productDto.setSku(product.getSku());
                List<ProductImage> productImages = this.productImageRepo.findByProductId(product.getId());
                if (!productImages.isEmpty()) {
                    ProductImage firstImage = productImages.get(0);
                    ProductImageDto mainImage = new ProductImageDto();
                    mainImage.setImage(firstImage.getImage());
                    productDto.setMainImage(mainImage);
                }

                products.add(productDto);
            }
        } catch (Exception e) {
            this.LOGGER.error("Error while fetching all products");
            e.printStackTrace();
        }

        return products;
    }

    @Transactional
    public void deleteProduct(Integer productId) {
        Product product = productRepo.findById(productId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        if (!product.getCartItems().isEmpty()) throw new ResponseStatusException(CONFLICT, "This product has shopping history. Deactivate it instead.");
        productRepo.delete(product);
    }

    @Transactional
    public void removeImage(int id, int imageId) {
        ProductImage image = productImageRepo.findById(imageId).filter(i -> i.getProductId().equals(id))
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        productImageRepo.delete(image);
    }
}
