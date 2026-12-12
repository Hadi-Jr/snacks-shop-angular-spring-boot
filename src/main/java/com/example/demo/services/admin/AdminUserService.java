package com.example.demo.services.admin;

import com.example.demo.enums.UserRole;
import com.example.demo.model.entities.User;
import com.example.demo.repositories.UserRepo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminUserService {
    private final Logger LOGGER = LogManager.getLogger(AdminUserService.class);

    @Autowired
    private UserRepo userRepo;

    public int totalCustomers() {
        int totalCustomers = 0;

        try {
            for(User user : this.userRepo.findAll()) {
                if (!user.getUserRole().equals(UserRole.ADMIN)) {
                    ++totalCustomers;
                }
            }
        } catch (Exception var5) {
            this.LOGGER.error("Error");
        }

        return totalCustomers;
    }
}
