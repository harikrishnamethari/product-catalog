// File: src/main/java/com/streamoid/catalog/service/ProductService.java
package com.streamoid.catalog.service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import com.streamoid.catalog.dto.UploadResponse;
import com.streamoid.catalog.dto.ValidationError;
import com.streamoid.catalog.model.Product;
import com.streamoid.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    
    @Transactional
    public UploadResponse uploadProducts(MultipartFile file) throws IOException {
        List<ValidationError> failed = new ArrayList<>();
        int stored = 0;
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
             CSVReader csvReader = new CSVReader(reader)) {
            
            List<String[]> rows = csvReader.readAll();
            
            if (rows.isEmpty()) {
                throw new IllegalArgumentException("CSV file is empty");
            }
            
            // Skip header row
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                
                try {
                    Product product = parseAndValidateRow(row, i + 1);
                    
                    // Check for duplicate SKU
                    if (productRepository.existsBySku(product.getSku())) {
                        failed.add(new ValidationError(i + 1, product.getSku(), "Duplicate SKU"));
                        continue;
                    }
                    
                    productRepository.save(product);
                    stored++;
                } catch (ValidationException e) {
                    failed.add(new ValidationError(i + 1, row.length > 0 ? row[0] : "unknown", e.getMessage()));
                }
            }
        } catch (CsvException e) {
            throw new IOException("Error parsing CSV file: " + e.getMessage(), e);
        }
        
        return new UploadResponse(stored, failed);
    }
    
    private Product parseAndValidateRow(String[] row, int rowNumber) throws ValidationException {
        if (row.length < 8) {
            throw new ValidationException("Insufficient columns in row");
        }
        
        String sku = row[0].trim();
        String name = row[1].trim();
        String brand = row[2].trim();
        String color = row[3].trim();
        String size = row[4].trim();
        
        // Validate required fields
        if (sku.isEmpty()) {
            throw new ValidationException("SKU is required");
        }
        if (name.isEmpty()) {
            throw new ValidationException("Name is required");
        }
        if (brand.isEmpty()) {
            throw new ValidationException("Brand is required");
        }
        
        // Parse and validate MRP
        Double mrp;
        try {
            mrp = Double.parseDouble(row[5].trim());
            if (mrp < 0) {
                throw new ValidationException("MRP must be non-negative");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid MRP value");
        }
        
        // Parse and validate Price
        Double price;
        try {
            price = Double.parseDouble(row[6].trim());
            if (price < 0) {
                throw new ValidationException("Price must be non-negative");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid price value");
        }
        
        // Validate price <= mrp
        if (price > mrp) {
            throw new ValidationException("Price cannot be greater than MRP");
        }
        
        // Parse and validate Quantity
        Integer quantity;
        try {
            quantity = Integer.parseInt(row[7].trim());
            if (quantity < 0) {
                throw new ValidationException("Quantity must be non-negative");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid quantity value");
        }
        
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setBrand(brand);
        product.setColor(color.isEmpty() ? null : color);
        product.setSize(size.isEmpty() ? null : size);
        product.setMrp(mrp);
        product.setPrice(price);
        product.setQuantity(quantity);
        
        return product;
    }
    
    public Page<Product> getAllProducts(int page, int limit) {
        Pageable pageable = PageRequest.of(page, limit);
        return productRepository.findAll(pageable);
    }
    
    public Page<Product> searchProducts(String brand, String color, Double minPrice, Double maxPrice, int page, int limit) {
        Pageable pageable = PageRequest.of(page, limit);
        return productRepository.searchProducts(brand, color, minPrice, maxPrice, pageable);
    }
}