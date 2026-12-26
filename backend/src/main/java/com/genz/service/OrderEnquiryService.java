package com.genz.service;

import com.genz.dto.request.OrderEnquiryRequest;
import com.genz.dto.response.OrderEnquiryResponse;
import com.genz.entity.*;
import com.genz.exception.ResourceNotFoundException;
import com.genz.repository.OrderEnquiryRepository;
import com.genz.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderEnquiryService {

    private final OrderEnquiryRepository orderEnquiryRepository;
    private final ProductRepository productRepository;
    private final CustomerService customerService;
    private final EmailNotificationService emailNotificationService;
    private final ReferenceCodeGenerator referenceCodeGenerator;

    @Transactional
    public OrderEnquiryResponse createOrderEnquiry(OrderEnquiryRequest request) {
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            var existingOpt = orderEnquiryRepository.findByIdempotencyKey(request.getIdempotencyKey().trim());
            if (existingOpt.isPresent()) {
                return toResponse(existingOpt.get());
            }
        }

        Customer customer = customerService.findOrCreate(
                request.getCustomerName(), request.getMobileNumber(), request.getEmail());

        OrderEnquiry order = OrderEnquiry.builder()
                .referenceCode(referenceCodeGenerator.generate("GNZ-ORD"))
                .idempotencyKey(blankToNull(request.getIdempotencyKey()))
                .customer(customer)
                .customerName(request.getCustomerName().trim())
                .mobileNumber(request.getMobileNumber().trim())
                .email(request.getEmail().trim().toLowerCase())
                .notes(blankToNull(request.getNotes()))
                .status(OrderEnquiryStatus.NEW)
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (OrderEnquiryRequest.OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findByIdAndActiveTrue(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Active product not found: " + itemReq.getProductId()));
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            total = total.add(lineTotal);

            OrderEnquiryItem item = OrderEnquiryItem.builder()
                    .product(product)
                    .productNameSnapshot(product.getProductName())
                    .unitPriceSnapshot(product.getPrice())
                    .selectedSize(itemReq.getSelectedSize().trim())
                    .selectedColour(itemReq.getSelectedColour().trim())
                    .quantity(itemReq.getQuantity())
                    .lineTotal(lineTotal)
                    .build();
            order.addItem(item);
        }

        order.setTotalEstimatedAmount(total);
        order = orderEnquiryRepository.save(order);

        EmailNotificationService.MailResult result = emailNotificationService.sendOrderEnquiry(order);
        order.setNotificationStatus(result.status());
        order.setNotificationError(result.errorMessage());
        order.setNotificationAttempts(1);
        order.setLastNotificationAttemptAt(Instant.now());

        return toResponse(orderEnquiryRepository.save(order));
    }

    @Transactional(readOnly = true)
    public Page<OrderEnquiryResponse> getOrders(OrderEnquiryStatus status, Pageable pageable) {
        if (status != null) {
            return orderEnquiryRepository.findByStatus(status, pageable).map(this::toResponse);
        }
        return orderEnquiryRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderEnquiryResponse getById(Long id) {
        OrderEnquiry o = orderEnquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order enquiry not found with ID: " + id));
        return toResponse(o);
    }

    @Transactional
    public OrderEnquiryResponse updateStatus(Long id, OrderEnquiryStatus newStatus) {
        OrderEnquiry o = orderEnquiryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order enquiry not found with ID: " + id));
        o.setStatus(newStatus);
        return toResponse(orderEnquiryRepository.save(o));
    }

    private OrderEnquiryResponse toResponse(OrderEnquiry o) {
        List<OrderEnquiryResponse.OrderEnquiryItemResponse> items = o.getItems().stream()
                .map(i -> OrderEnquiryResponse.OrderEnquiryItemResponse.builder()
                        .productId(i.getProduct().getId())
                        .productName(i.getProductNameSnapshot())
                        .unitPrice(i.getUnitPriceSnapshot())
                        .selectedSize(i.getSelectedSize())
                        .selectedColour(i.getSelectedColour())
                        .quantity(i.getQuantity())
                        .lineTotal(i.getLineTotal())
                        .build())
                .toList();

        return OrderEnquiryResponse.builder()
                .id(o.getId())
                .referenceCode(o.getReferenceCode())
                .customerName(o.getCustomerName())
                .mobileNumber(o.getMobileNumber())
                .email(o.getEmail())
                .notes(o.getNotes())
                .totalEstimatedAmount(o.getTotalEstimatedAmount())
                .status(o.getStatus())
                .notificationStatus(o.getNotificationStatus())
                .notificationError(o.getNotificationError())
                .items(items)
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .build();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
