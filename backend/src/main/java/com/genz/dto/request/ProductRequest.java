package com.genz.dto.request;

import com.genz.entity.ProductCategory;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    @Size(max = 60)
    private String sku;

    @NotBlank(message = "Product name is required")
    @Size(max = 160)
    private String productName;

    @NotBlank(message = "Description is required")
    @Size(max = 2000)
    private String description;

    @NotNull(message = "Category is required")
    private ProductCategory category;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;

    @NotBlank(message = "Available sizes are required (comma-separated)")
    @Size(max = 120)
    private String availableSizes;

    @NotBlank(message = "Available colours are required (comma-separated)")
    @Size(max = 255)
    private String availableColours;

    @Size(max = 500)
    private String imageUrl;

    @Builder.Default
    private boolean sample = false;

    @Builder.Default
    private boolean active = true;
}
