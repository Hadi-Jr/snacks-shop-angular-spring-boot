package com.example.demo.controllers.guest;

import com.example.demo.model.dtos.OrderReqDto;
import com.example.demo.model.dtos.OrderResDto;
import com.example.demo.services.general.GeneralCartService;
import com.example.demo.services.general.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/guest/order")
public class GuestOrderController {
    @Autowired private GeneralCartService carts;
    @Autowired private OrderService orders;

    @PostMapping("/place-order")
    public OrderResDto placeOrder(@RequestBody OrderReqDto delivery, HttpServletRequest request) {
        return carts.checkout(delivery, null, request.getSession().getId());
    }

    @GetMapping("/get-guest-order")
    public List<OrderResDto> history(HttpServletRequest request) {
        return orders.guestHistory(request.getSession().getId());
    }

    @GetMapping("/get-guest-order-by-number/{orderNumber}")
    public OrderResDto receipt(@PathVariable String orderNumber, HttpServletRequest request) {
        return orders.guestReceipt(orderNumber, request.getSession().getId());
    }
}
