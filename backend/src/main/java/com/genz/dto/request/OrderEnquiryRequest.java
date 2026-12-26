package com.genz.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEnquiryRequest {

    @Size(max = 80)
    private String idempotencyKey;

    @NotBlank(message = "Customer name is required")
    @Size(max = 120)
    private String customerName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[+]?[0-9\s-]{10,16}$", message = "Enter a valid mobile number")
    private String mobileNumber;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 160)
    private String email;

    @Size(max = 1500)
    private String notes;

    @NotEmpty(message = "At least one product must be included")
    @Valid
    private List<OrderItemRequest> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderItemRequest {
        @NotNull(message = "Product ID is required")
        private Long productId;

        @NotBlank(message = "Selected size is required")
        @Size(max = 30)
        private String selectedSize;

        @NotBlank(message = "Selected colour is required")
        @Size(max = 60)
        private String selectedColour;

        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 50, message = "Quantity per item cannot exceed 50")
        private int quantity;
    }
}
