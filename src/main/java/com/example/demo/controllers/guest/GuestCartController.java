package com.example.demo.controllers.guest;

import com.example.demo.model.dtos.CartDto;
import com.example.demo.services.general.GeneralCartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/guest/cart")
public class GuestCartController {
    @Autowired private GeneralCartService cartService;

    @PostMapping("/add-to-cart/{productId}/{quantity}")
    public void add(HttpServletRequest request, @PathVariable int productId, @PathVariable int quantity,
                    @RequestParam(required = false) Integer variationId) {
        cartService.add(null, request.getSession().getId(), productId, variationId, quantity);
    }

    @GetMapping("/get-guest-cart")
    public CartDto get(HttpServletRequest request) {
        return cartService.get(null, request.getSession().getId());
    }
}
