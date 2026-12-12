package com.example.demo.controllers.general;

import com.example.demo.model.entities.User;
import com.example.demo.services.general.GeneralCartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/general/cartItem")
public class GeneralCartItemController {
    @Autowired private GeneralCartService cartService;

    @DeleteMapping("/remove-item/{itemId}")
    public void remove(@PathVariable int itemId, @AuthenticationPrincipal User user, HttpServletRequest request) {
        cartService.change(user == null ? null : user.getUserId(),
                user == null ? request.getSession().getId() : null, itemId, 0);
    }

    @PostMapping("/increase-quantity/{itemId}")
    public void increase(@PathVariable int itemId, @AuthenticationPrincipal User user, HttpServletRequest request) {
        cartService.change(user == null ? null : user.getUserId(),
                user == null ? request.getSession().getId() : null, itemId, 1);
    }

    @PostMapping("/decrease-quantity/{itemId}")
    public void decrease(@PathVariable int itemId, @AuthenticationPrincipal User user, HttpServletRequest request) {
        cartService.change(user == null ? null : user.getUserId(),
                user == null ? request.getSession().getId() : null, itemId, -1);
    }
}
