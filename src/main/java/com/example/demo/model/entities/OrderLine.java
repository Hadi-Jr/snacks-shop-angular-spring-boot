package com.example.demo.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Embeddable
public class OrderLine {
    private Integer productId;
    private String productName;
    private String variationValue;
    private int quantity;
    @Column(precision = 19, scale = 2)
    private BigDecimal price;
}
