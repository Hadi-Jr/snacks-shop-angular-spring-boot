package com.example.demo.model.dtos;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import com.example.demo.enums.OrderStatus;
import lombok.Data;
import com.example.demo.model.entities.OrderLine;

@Data
public class OrderResDto {
    private Integer orderId;
    private OrderStatus orderStatus;
    private Timestamp orderDate;
    private String orderNumber;
    private Double totalAmount;
    private String trackingNumber;
    private Date estDeliveryDate;
    private String name;
    private String email;
    private Integer userId;
    private String street;
    private String city;
    private String state;
    private String zip;
    private String country;
    private String phone;
    private List<OrderLine> products;
}