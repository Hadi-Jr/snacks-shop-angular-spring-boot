package com.example.demo.services.customer;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.example.demo.model.dtos.FavoriteDto;
import com.example.demo.model.dtos.ProductDto;
import com.example.demo.model.dtos.ProductImageDto;
import com.example.demo.model.entities.Favorites;
import com.example.demo.model.entities.Product;
import com.example.demo.model.entities.ProductImage;
import com.example.demo.repositories.FavoritesRepo;
import com.example.demo.repositories.ProductImageRepo;
import com.example.demo.repositories.ProductRepo;
import com.example.demo.repositories.UserRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerFavoritesService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerFavoritesService.class);

    @Autowired
    private ProductImageRepo productImageRepo;
    @Autowired
    private FavoritesRepo favoritesRepo;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private ProductRepo productRepo;

    public void addToFavorites(Integer userId, Integer productId) {
        try {
            Favorites favorite = new Favorites();
            favorite.setProductId(productId);
            favorite.setUserId(userId);
            this.favoritesRepo.save(favorite);
        } catch (Exception e) {
            LOGGER.error("Error while adding to favorites", e);
        }

    }

    public List<FavoriteDto> getUserFavorites(Integer userId) {
        List<FavoriteDto> favorites = new ArrayList();

        try {
            for(Favorites favorite : this.favoritesRepo.findAllByUserId(userId)) {
                FavoriteDto favoriteDto = new FavoriteDto();
                ProductDto productDto = new ProductDto();
                Product product = this.productRepo.findById(favorite.getProductId()).orElse(null);
                productDto.setId(product.getId());
                productDto.setProductName(product.getProductName());
                productDto.setBrand(product.getBrand());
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

                favoriteDto.setId(favorite.getId());
                favoriteDto.setFavoriteProduct(productDto);
                favorites.add(favoriteDto);
            }
        } catch (Exception e) {
            LOGGER.error("Error while getting favorites", e);
        }

        return favorites;
    }

    public void removeProductFromFavorites(Integer userId, Integer productId) {
        try {
            Optional<Favorites> favorite = this.favoritesRepo.findByUserIdAndProductId(userId, productId);
            if (favorite.isPresent()) {
                this.favoritesRepo.delete(favorite.get());
            }
        } catch (Exception e) {
            LOGGER.error("Error while removing from favorites", e);
        }
    }
}
