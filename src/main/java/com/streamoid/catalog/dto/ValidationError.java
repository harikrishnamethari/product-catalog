// File: src/main/java/com/streamoid/catalog/dto/ValidationError.java
package com.streamoid.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ValidationError {
    private int row;
    private String sku;
    private String reason;
}