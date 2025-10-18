// File: src/test/java/com/streamoid/catalog/service/ProductServiceTest.java
package com.streamoid.catalog.service;

import com.streamoid.catalog.dto.UploadResponse;
import com.streamoid.catalog.model.Product;
import com.streamoid.catalog.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    
    @Mock
    private ProductRepository productRepository;
    
    @InjectMocks
    private ProductService productService;
    
    @BeforeEach
    void setUp() {
        // Setup common test data if needed
    }
    
    @Test
    void testUploadProducts_ValidCSV() throws IOException {
        String csvContent = """
                sku,name,brand,color,size,mrp,price,quantity
                TEST-001,Test Product,TestBrand,Red,M,1000,800,10
                TEST-002,Test Product 2,TestBrand,Blue,L,1500,1200,5
                """;
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "products.csv",
                "text/csv",
                csvContent.getBytes()
        );
        
        when(productRepository.existsBySku(anyString())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);
        
        UploadResponse response = productService.uploadProducts(file);
        
        assertEquals(2, response.getStored());
        assertEquals(0, response.getFailed().size());
        verify(productRepository, times(2)).save(any(Product.class));
    }
    
    @Test
    void testUploadProducts_InvalidPrice() throws IOException {
        String csvContent = """
                sku,name,brand,color,size,mrp,price,quantity
                TEST-001,Test Product,TestBrand,Red,M,800,1000,10
                """;
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "products.csv",
                "text/csv",
                csvContent.getBytes()
        );
        
        UploadResponse response = productService.uploadProducts(file);
        
        assertEquals(0, response.getStored());
        assertEquals(1, response.getFailed().size());
        assertTrue(response.getFailed().get(0).getReason().contains("Price cannot be greater than MRP"));
    }
    
    @Test
    void testUploadProducts_NegativeQuantity() throws IOException {
        String csvContent = """
                sku,name,brand,color,size,mrp,price,quantity
                TEST-001,Test Product,TestBrand,Red,M,1000,800,-5
                """;
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "products.csv",
                "text/csv",
                csvContent.getBytes()
        );
        
        UploadResponse response = productService.uploadProducts(file);
        
        assertEquals(0, response.getStored());
        assertEquals(1, response.getFailed().size());
        assertTrue(response.getFailed().get(0).getReason().contains("Quantity must be non-negative"));
    }
    
    @Test
    void testUploadProducts_MissingRequiredFields() throws IOException {
        String csvContent = """
                sku,name,brand,color,size,mrp,price,quantity
                ,Test Product,TestBrand,Red,M,1000,800,10
                """;
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "products.csv",
                "text/csv",
                csvContent.getBytes()
        );
        
        UploadResponse response = productService.uploadProducts(file);
        
        assertEquals(0, response.getStored());
        assertEquals(1, response.getFailed().size());
        assertTrue(response.getFailed().get(0).getReason().contains("SKU is required"));
    }
    
    @Test
    void testUploadProducts_DuplicateSKU() throws IOException {
        String csvContent = """
                sku,name,brand,color,size,mrp,price,quantity
                TEST-001,Test Product,TestBrand,Red,M,1000,800,10
                """;
        
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "products.csv",
                "text/csv",
                csvContent.getBytes()
        );
        
        when(productRepository.existsBySku("TEST-001")).thenReturn(true);
        
        UploadResponse response = productService.uploadProducts(file);
        
        assertEquals(0, response.getStored());
        assertEquals(1, response.getFailed().size());
        assertTrue(response.getFailed().get(0).getReason().contains("Duplicate SKU"));
    }
    
    @Test
    void testGetAllProducts() {
        Product p1 = new Product(1L, "TEST-001", "Product 1", "Brand1", "Red", "M", 1000.0, 800.0, 10);
        Product p2 = new Product(2L, "TEST-002", "Product 2", "Brand2", "Blue", "L", 1500.0, 1200.0, 5);
        List<Product> products = Arrays.asList(p1, p2);
        Page<Product> page = new PageImpl<>(products);
        
        when(productRepository.findAll(any(PageRequest.class))).thenReturn(page);
        
        Page<Product> result = productService.getAllProducts(0, 10);
        
        assertEquals(2, result.getContent().size());
        verify(productRepository, times(1)).findAll(any(PageRequest.class));
    }
    
    @Test
    void testSearchProducts_ByBrand() {
        Product p1 = new Product(1L, "TEST-001", "Product 1", "TestBrand", "Red", "M", 1000.0, 800.0, 10);
        List<Product> products = Arrays.asList(p1);
        Page<Product> page = new PageImpl<>(products);
        
        when(productRepository.searchProducts(
                eq("TestBrand"), 
                isNull(), 
                isNull(), 
                isNull(), 
                any(PageRequest.class)
        )).thenReturn(page);
        
        Page<Product> result = productService.searchProducts("TestBrand", null, null, null, 0, 10);
        
        assertEquals(1, result.getContent().size());
        assertEquals("TestBrand", result.getContent().get(0).getBrand());
    }
    
    @Test
    void testSearchProducts_ByPriceRange() {
        Product p1 = new Product(1L, "TEST-001", "Product 1", "Brand1", "Red", "M", 1000.0, 800.0, 10);
        List<Product> products = Arrays.asList(p1);
        Page<Product> page = new PageImpl<>(products);
        
        when(productRepository.searchProducts(
                isNull(), 
                isNull(), 
                eq(500.0), 
                eq(1000.0), 
                any(PageRequest.class)
        )).thenReturn(page);
        
        Page<Product> result = productService.searchProducts(null, null, 500.0, 1000.0, 0, 10);
        
        assertEquals(1, result.getContent().size());
        assertTrue(result.getContent().get(0).getPrice() >= 500.0);
        assertTrue(result.getContent().get(0).getPrice() <= 1000.0);
    }
}