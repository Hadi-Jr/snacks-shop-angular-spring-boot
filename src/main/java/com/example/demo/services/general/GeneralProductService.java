package com.example.demo.services.general;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.demo.model.dtos.ProductDetailsDto;
import com.example.demo.model.dtos.ProductDto;
import com.example.demo.model.dtos.ProductImageDto;
import com.example.demo.model.dtos.VariationDto;
import com.example.demo.model.entities.Product;
import com.example.demo.model.entities.ProductImage;
import com.example.demo.model.entities.ProductVariation;
import com.example.demo.repositories.ProductImageRepo;
import com.example.demo.repositories.ProductRepo;
import com.example.demo.repositories.ProductVariationRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GeneralProductService {
    private static final Logger LOGGER = LoggerFactory.getLogger(GeneralProductService.class);

    @Autowired
    private ProductRepo productRepo;
    @Autowired private com.example.demo.repositories.CategoryRepo categoryRepo;
    @Autowired
    private ProductImageRepo productImageRepo;
    @Autowired
    private ProductVariationRepo productVariationRepo;

    public List<ProductDto> getAllProducts() {
        return cards(productRepo.findAll());
    }

    public List<ProductDto> getCategoryProducts(int categoryId) {
        var ids = new java.util.HashSet<Integer>();
        ids.add(categoryId);
        var categories = categoryRepo.findAll();
        boolean added;
        do {
            added = false;
            for (var c : categories) if (c.getParentCategory() != null && ids.contains(c.getParentCategory().getCategoryId()))
                added |= ids.add(c.getCategoryId());
        } while (added);
        return cards(productRepo.findByCategoryIdIn(ids));
    }

    private List<ProductDto> cards(List<Product> products) {
        var packed = productVariationRepo.packedProductIds();
        List<ProductDto> result = new ArrayList<>();
        for (Product product : products) {
            ProductDto productDto = new ProductDto();
            productDto.setId(product.getId());
            productDto.setFeatured(product.getFeatured());
            productDto.setUnavailable(product.getStatus() == com.example.demo.enums.ProductStatus.NOT_AVAILABLE);
            productDto.setHasPacks(packed.contains(product.getId()));
            productDto.setProductName(product.getProductName());
            productDto.setBrand(product.getBrand());
            if (product.getCategory() != null) productDto.setCategoryName(product.getCategory().getCategoryName());
            productDto.setQuantity(product.getQuantity());
            productDto.setPrice(product.getPrice());
            productDto.setPromo(product.getPromo());
            List<ProductImage> productImages = this.productImageRepo.findByProductId(product.getId());
            if (!productImages.isEmpty()) {
                ProductImage firstImage = productImages.get(0);
                ProductImageDto mainImage = new ProductImageDto();
                mainImage.setImage(firstImage.getImage());
                productDto.setMainImage(mainImage);
            }

            result.add(productDto);
        }
        return result;
    }

    public ProductDetailsDto getProductDetails(int productId) {
        ProductDetailsDto productDetails = new ProductDetailsDto();
        List<VariationDto> variations = new ArrayList();
        List<ProductImageDto> images = new ArrayList();

        try {
            Optional<Product> product = this.productRepo.findById(productId);
            if (!product.isPresent()) {
                throw new Exception();
            }

            productDetails.setFeatured(product.get().getFeatured());
            productDetails.setProductId(productId);
            productDetails.setProductName((product.get()).getProductName());
            productDetails.setBrand((product.get()).getBrand());
            productDetails.setQuantity((product.get()).getQuantity());
            productDetails.setPrice((product.get()).getPrice());
            productDetails.setPromo((product.get()).getPromo());
            productDetails.setStatus((product.get()).getStatus());
            productDetails.setLongDescription((product.get()).getLongDescription());
            productDetails.setShortDescription((product.get()).getShortDescription());
            productDetails.setSku((product.get()).getSku());
            productDetails.setCategoryId((product.get()).getCategoryId());
            List<ProductImage> productImages = this.productImageRepo.findByProductId(productId);
            if (!productImages.isEmpty()) {
                for(ProductImage productImage : productImages) {
                    ProductImageDto imageDto = new ProductImageDto();
                    imageDto.setImageId(productImage.getImageId());
                    imageDto.setImage(productImage.getImage());
                    images.add(imageDto);
                }
            }

            productDetails.setImages(images);
            List<ProductVariation> productVariations = this.productVariationRepo.findByProductId(productId);
            if (!productVariations.isEmpty()) {
                for(ProductVariation productVariation : productVariations) {
                    VariationDto variationDto = new VariationDto();
                    variationDto.setVariationId(productVariation.getVariationId());
                    variationDto.setVariationCode(productVariation.getVariationCode());
                    variationDto.setVariationPrice(productVariation.getVariationPrice());
                    String optionValue = productVariation.getOptionValue();
                    variationDto.setOptionName(productVariation.getOptionName());
                    variationDto.setOptionValue(optionValue);
                    variations.add(variationDto);
                }
            }

            productDetails.setVariations(variations);
        } catch (Exception e) {
            LOGGER.error("Error while fetching product details");
        }

        return productDetails;
    }
}
