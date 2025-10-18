// File: src/main/java/com/streamoid/catalog/repository/ProductRepository.java
package com.streamoid.catalog.repository;

import com.streamoid.catalog.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsBySku(String sku);
    
    @Query("SELECT p FROM Product p WHERE " +
           "(:brand IS NULL OR p.brand = :brand) AND " +
           "(:color IS NULL OR p.color = :color) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice)")
    Page<Product> searchProducts(
        @Param("brand") String brand,
        @Param("color") String color,
        @Param("minPrice") Double minPrice,
        @Param("maxPrice") Double maxPrice,
        Pageable pageable
    );
}