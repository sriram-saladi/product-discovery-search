
package com.example.demo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String brand;
    private String category;

    private double price;
    private double rating;
    private int popularity;
    private int stock;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Product() {
    }
}
