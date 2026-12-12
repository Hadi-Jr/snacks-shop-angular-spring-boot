package com.example.demo.controllers.admin;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.model.dtos.OrderResDto;
import com.example.demo.services.admin.AdminOrdersService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(
        path = {"/admin/order"}
)
public class AdminOrderController {
    private final Logger LOGGER = LogManager.getLogger(AdminOrderController.class);
    @Autowired
    private AdminOrdersService adminOrdersService;

    @GetMapping("/dashboard")
    public com.example.demo.model.dtos.DashboardDto dashboard() { return adminOrdersService.dashboard(); }

    @GetMapping(path = "/total-orders")
    public int getTotalOrders() {
        int total = 0;

        try {
            total = this.adminOrdersService.getTotalOrders();
        } catch (Exception e) {
            this.LOGGER.error("Error while retrieving total orders", e);
        }

        return total;
    }

    @GetMapping(path = "/all-orders")
    public List<OrderResDto> getAllOrders() {
        List<OrderResDto> orders = new ArrayList();

        try {
            orders = this.adminOrdersService.getAllOrders();
        } catch (Exception e) {
            this.LOGGER.error("Error while retrieving orders", e);
        }

        return orders;
    }

    @GetMapping(path = "/total-revenue")
    public double getRevenue() {
        double revenue = 0.0;

        try {
            revenue = this.adminOrdersService.getRevenue();
        } catch (Exception e) {
            this.LOGGER.error("Error while retrieving revenue", e);
        }

        return revenue;
    }

    @Autowired private com.example.demo.services.general.OrderService orderService;
    @org.springframework.web.bind.annotation.PutMapping("/{id}/status/{next}")
    public void status(@org.springframework.web.bind.annotation.PathVariable int id,
                       @org.springframework.web.bind.annotation.PathVariable com.example.demo.enums.OrderStatus next) {
        orderService.changeStatus(id, next);
    }
}
