package com.genz.controller;

import com.genz.dto.request.ProductRequest;
import com.genz.dto.request.StatusUpdateRequest;
import com.genz.dto.response.*;
import com.genz.entity.AppointmentStatus;
import com.genz.entity.OrderEnquiryStatus;
import com.genz.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@Tag(name = "Admin Dashboard", description = "JWT-protected management endpoints for GENZ")
public class AdminController {

    private final AdminDashboardService dashboardService;
    private final ProductService productService;
    private final AppointmentService appointmentService;
    private final OrderEnquiryService orderEnquiryService;
    private final ContactEnquiryService contactEnquiryService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get live dashboard counts from MySQL")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getSummary()));
    }

    @GetMapping("/products")
    @Operation(summary = "List all products (active and inactive) for admin")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> listProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(productService.getAllProductsForAdmin(pageable)));
    }

    @PostMapping("/products")
    @Operation(summary = "Create a new product")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created", productService.createProduct(request)));
    }

    @PutMapping("/products/{id}")
    @Operation(summary = "Update an existing product")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Product updated", productService.updateProduct(id, request)));
    }

    @DeleteMapping("/products/{id}")
    @Operation(summary = "Deactivate (default) or hard-delete a product")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean hard) {
        productService.deactivateOrDeleteProduct(id, hard);
        return ResponseEntity.ok(ApiResponse.ok(hard ? "Product deleted" : "Product deactivated", null));
    }

    @PostMapping(value = "/products/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a JPEG, PNG, or WebP product image")
    public ResponseEntity<ApiResponse<ProductResponse>> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok("Image uploaded", productService.uploadProductImage(id, file)));
    }

    @GetMapping("/appointments")
    @Operation(summary = "Search and filter appointment requests")
    public ResponseEntity<ApiResponse<Page<AppointmentResponse>>> listAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(appointmentService.searchAppointments(status, q, pageable)));
    }

    @GetMapping("/appointments/{id}")
    @Operation(summary = "Get single appointment details")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointment(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(appointmentService.getById(id)));
    }

    @PutMapping("/appointments/{id}/status")
    @Operation(summary = "Update appointment status (PENDING, CONFIRMED, CANCELLED, COMPLETED)")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateAppointmentStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest<AppointmentStatus> request) {
        return ResponseEntity.ok(ApiResponse.ok("Appointment status updated",
                appointmentService.updateStatus(id, request.getStatus())));
    }

    @PostMapping("/appointments/{id}/resend-email")
    @Operation(summary = "Retry sending appointment notification email")
    public ResponseEntity<ApiResponse<AppointmentResponse>> resendAppointmentEmail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Email notification retried",
                appointmentService.retryEmailNotification(id)));
    }

    @GetMapping("/orders")
    @Operation(summary = "List customer order enquiries")
    public ResponseEntity<ApiResponse<Page<OrderEnquiryResponse>>> listOrders(
            @RequestParam(required = false) OrderEnquiryStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(orderEnquiryService.getOrders(status, pageable)));
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "Get single order enquiry details")
    public ResponseEntity<ApiResponse<OrderEnquiryResponse>> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(orderEnquiryService.getById(id)));
    }

    @PutMapping("/orders/{id}/status")
    @Operation(summary = "Update order enquiry status")
    public ResponseEntity<ApiResponse<OrderEnquiryResponse>> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest<OrderEnquiryStatus> request) {
        return ResponseEntity.ok(ApiResponse.ok("Order status updated",
                orderEnquiryService.updateStatus(id, request.getStatus())));
    }

    @GetMapping("/contacts")
    @Operation(summary = "List contact enquiries")
    public ResponseEntity<ApiResponse<Page<ContactEnquiryResponse>>> listContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(contactEnquiryService.listAll(pageable)));
    }
}
