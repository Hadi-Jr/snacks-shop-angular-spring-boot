package com.example.demo.controllers.customer;

import com.example.demo.model.dtos.CartDto;
import com.example.demo.services.general.GeneralCartService;
import com.example.demo.model.entities.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customer/cart")
public class CustomerCartController {
    @Autowired private GeneralCartService cartService;

    @PostMapping("/add-to-cart/{userId}/{productId}/{quantity}")
    public void add(@AuthenticationPrincipal User user, @PathVariable Integer userId, @PathVariable int productId, @PathVariable int quantity,
                    @RequestParam(required = false) Integer variationId) {
        if (!user.getUserId().equals(userId)) throw new ResponseStatusException(FORBIDDEN);
        cartService.add(user.getUserId(), null, productId, variationId, quantity);
    }

    @GetMapping("/get-user-cart/{userId}")
    public CartDto get(@AuthenticationPrincipal User user, @PathVariable Integer userId) {
        if (!user.getUserId().equals(userId)) throw new ResponseStatusException(FORBIDDEN);
        return cartService.get(user.getUserId(), null);
    }
}
