package com.example.demo.model.entities;

import com.example.demo.enums.ProductStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import lombok.Generated;

@Entity
@Table(name = "product")
@Data
public class Product {
    public Double getSellingPrice() {
        return promo != null && promo > 0 ? promo : price;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer id;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "short_description", length = 3000)
    private String shortDescription;

    @Column(name = "long_description", length = 3000)
    private String longDescription;

    @Column(name = "brand")
    private String brand;
    private Boolean featured;

    @Column(name = "sku")
    private String sku;

    @Column(name = "status")
    private ProductStatus status;

    @Column(name = "quantity")
    private int quantity;

    @Column(name = "price")
    private Double price;

    @Column(name = "promo")
    private Double promo;

    @Column(name = "on_discount")
    private Boolean onDiscount;

    @Column(name = "created_date")
    private LocalDateTime createdDate;

    @Column(name = "category_id")
    private Integer categoryId;

    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = {CascadeType.ALL}, orphanRemoval = true)
    private List<ProductVariation> variations;

    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = {CascadeType.ALL}, orphanRemoval = true)
    private List<ProductImage> images;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "category_id", insertable = false, updatable = false)
    private Category category;

    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = {CascadeType.ALL}, orphanRemoval = true)
    private List<CartItem> cartItems;
}
