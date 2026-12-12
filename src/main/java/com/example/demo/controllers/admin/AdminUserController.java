package com.example.demo.controllers.admin;

import com.example.demo.services.admin.AdminUserService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/admin/user")
public class AdminUserController {

    private final Logger LOGGER = LogManager.getLogger(AdminUserController.class);

    @Autowired
    private AdminUserService adminUserService;

    @GetMapping(path = "/total-customers")
    public int totalCustomers() {
        int totalCustomers = 0;

        try {
            totalCustomers = this.adminUserService.totalCustomers();
        } catch (Exception var3) {
            this.LOGGER.error("Error");
        }

        return totalCustomers;
    }
}