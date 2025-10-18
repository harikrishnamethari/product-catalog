// File: src/main/java/com/streamoid/catalog/dto/UploadResponse.java
package com.streamoid.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class UploadResponse {
    private int stored;
    private List<ValidationError> failed;
}