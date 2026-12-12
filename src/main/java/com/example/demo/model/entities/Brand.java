package com.example.demo.model.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Brand {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(unique = true, nullable = false)
    private String name;
}