package com.example.demo.controllers.customer;

import com.example.demo.model.dtos.OrderReqDto;
import com.example.demo.model.dtos.OrderResDto;
import com.example.demo.services.general.GeneralCartService;
import com.example.demo.services.general.OrderService;
import com.example.demo.model.entities.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customer/order")
public class CustomerOrderController {
    @Autowired private GeneralCartService carts;
    @Autowired private OrderService orders;

    @PostMapping("/place-order")
    public OrderResDto placeOrder(@RequestBody OrderReqDto delivery, @AuthenticationPrincipal User user) {
        return carts.checkout(delivery, user.getUserId(), null);
    }

    @GetMapping("/get-customer-order/{userId}")
    public List<OrderResDto> history(@AuthenticationPrincipal User user, @PathVariable Integer userId) {
        if (!user.getUserId().equals(userId)) throw new ResponseStatusException(FORBIDDEN);
        return orders.customerHistory(userId);
    }
}
