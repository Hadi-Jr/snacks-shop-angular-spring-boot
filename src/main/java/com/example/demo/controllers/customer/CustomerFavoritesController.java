package com.example.demo.controllers.customer;


import java.util.ArrayList;
import java.util.List;

import com.example.demo.model.dtos.FavoriteDto;
import com.example.demo.services.customer.CustomerFavoritesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(
        path = {"/customer/favorites"}
)
public class CustomerFavoritesController {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerFavoritesService.class);

    @Autowired
    private CustomerFavoritesService customerFavoritesService;

    @GetMapping(path = "/add-to-favorite/{userId}/{productId}")
    public void addToFavorites(@PathVariable Integer userId, @PathVariable Integer productId) {
        try {
            this.customerFavoritesService.addToFavorites(userId, productId);
        } catch (Exception e) {
            LOGGER.error("Error while adding to favorites", e);
        }
    }

    @GetMapping(path = "/get-favorites/{userId}")
    public List<FavoriteDto> getUserFavorites(@PathVariable Integer userId) {
        List<FavoriteDto> favorites = new ArrayList();

        try {
            favorites = this.customerFavoritesService.getUserFavorites(userId);
        } catch (Exception e) {
            LOGGER.error("Error while getting favorites", e);
        }

        return favorites;
    }

    @DeleteMapping(path = "/delete-favorite/{userId}/{productId}")
    public void removeProductFromFavorites(@PathVariable Integer userId, @PathVariable Integer productId) {
        try {
            this.customerFavoritesService.removeProductFromFavorites(userId, productId);
        } catch (Exception e) {
            LOGGER.error("Error while removing from favorites", e);
        }
    }
}
