// File: src/test/java/com/streamoid/catalog/controller/ProductControllerTest.java
package com.streamoid.catalog.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.streamoid.catalog.dto.UploadResponse;
import com.streamoid.catalog.model.Product;
import com.streamoid.catalog.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ProductService productService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void testUploadProducts_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "products.csv",
                "text/csv",
                "sku,name,brand,color,size,mrp,price,quantity\nTEST-001,Product,Brand,Red,M,1000,800,10".getBytes()
        );
        
        UploadResponse response = new UploadResponse(1, Collections.emptyList());
        when(productService.uploadProducts(any())).thenReturn(response);
        
        mockMvc.perform(multipart("/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stored").value(1))
                .andExpect(jsonPath("$.failed").isEmpty());
    }
    
    @Test
    void testUploadProducts_EmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "products.csv",
                "text/csv",
                new byte[0]
        );
        
        mockMvc.perform(multipart("/upload").file(file))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetAllProducts() throws Exception {
        Product p1 = new Product(1L, "TEST-001", "Product 1", "Brand1", "Red", "M", 1000.0, 800.0, 10);
        List<Product> products = Arrays.asList(p1);
        Page<Product> page = new PageImpl<>(products);
        
        when(productService.getAllProducts(anyInt(), anyInt())).thenReturn(page);
        
        mockMvc.perform(get("/products")
                        .param("page", "0")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].sku").value("TEST-001"));
    }
    
    @Test
    void testSearchProducts_ByBrand() throws Exception {
        Product p1 = new Product(1L, "TEST-001", "Product 1", "TestBrand", "Red", "M", 1000.0, 800.0, 10);
        List<Product> products = Arrays.asList(p1);
        Page<Product> page = new PageImpl<>(products);
        
        when(productService.searchProducts(anyString(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(page);
        
        mockMvc.perform(get("/products/search")
                        .param("brand", "TestBrand")
                        .param("page", "0")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].brand").value("TestBrand"));
    }
    
    @Test
    void testSearchProducts_ByPriceRange() throws Exception {
        Product p1 = new Product(1L, "TEST-001", "Product 1", "Brand1", "Red", "M", 1000.0, 800.0, 10);
        List<Product> products = Arrays.asList(p1);
        Page<Product> page = new PageImpl<>(products);
        
        when(productService.searchProducts(any(), any(), anyDouble(), anyDouble(), anyInt(), anyInt()))
                .thenReturn(page);
        
        mockMvc.perform(get("/products/search")
                        .param("minPrice", "500")
                        .param("maxPrice", "1000")
                        .param("page", "0")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].price").value(800.0));
    }
    
    @Test
    void testSearchProducts_MultipleFilters() throws Exception {
        Product p1 = new Product(1L, "TEST-001", "Product 1", "TestBrand", "Red", "M", 1000.0, 800.0, 10);
        List<Product> products = Arrays.asList(p1);
        Page<Product> page = new PageImpl<>(products);
        
        when(productService.searchProducts(anyString(), anyString(), anyDouble(), anyDouble(), anyInt(), anyInt()))
                .thenReturn(page);
        
        mockMvc.perform(get("/products/search")
                        .param("brand", "TestBrand")
                        .param("color", "Red")
                        .param("minPrice", "500")
                        .param("maxPrice", "1000")
                        .param("page", "0")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].brand").value("TestBrand"))
                .andExpect(jsonPath("$.content[0].color").value("Red"));
    }
}