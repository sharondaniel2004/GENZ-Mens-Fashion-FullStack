package com.genz.dto.response;

import com.genz.entity.NotificationStatus;
import com.genz.entity.OrderEnquiryStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEnquiryResponse {
    private Long id;
    private String referenceCode;
    private String customerName;
    private String mobileNumber;
    private String email;
    private String notes;
    private BigDecimal totalEstimatedAmount;
    private OrderEnquiryStatus status;
    private NotificationStatus notificationStatus;
    private String notificationError;
    private List<OrderEnquiryItemResponse> items;
    private Instant createdAt;
    private Instant updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderEnquiryItemResponse {
        private Long productId;
        private String productName;
        private BigDecimal unitPrice;
        private String selectedSize;
        private String selectedColour;
        private int quantity;
        private BigDecimal lineTotal;
    }
}
