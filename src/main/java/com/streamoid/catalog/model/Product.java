// File: src/main/java/com/streamoid/catalog/model/Product.java
package com.streamoid.catalog.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String sku;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String brand;
    
    private String color;
    private String size;
    
    @Column(nullable = false)
    private Double mrp;
    
    @Column(nullable = false)
    private Double price;
    
    private Integer quantity;
}