package com.genz.controller;

import com.genz.dto.request.OrderEnquiryRequest;
import com.genz.dto.response.ApiResponse;
import com.genz.dto.response.OrderEnquiryResponse;
import com.genz.service.OrderEnquiryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order Enquiries (Public)", description = "Submit shirt order enquiries")
public class OrderEnquiryController {

    private final OrderEnquiryService orderEnquiryService;

    @PostMapping("/enquiry")
    @Operation(summary = "Submit an order enquiry from the cart")
    public ResponseEntity<ApiResponse<OrderEnquiryResponse>> create(@Valid @RequestBody OrderEnquiryRequest request) {
        OrderEnquiryResponse response = orderEnquiryService.createOrderEnquiry(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order enquiry received.", response));
    }
}
