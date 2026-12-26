package com.genz.dto.response;

import com.genz.entity.ProductCategory;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {
    private Long id;
    private String sku;
    private String productName;
    private String description;
    private ProductCategory category;
    private BigDecimal price;
    private List<String> availableSizes;
    private List<String> availableColours;
    private String imageUrl;
    private List<String> galleryImages;
    private boolean sample;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
