package com.genz.controller;

import com.genz.dto.request.ContactEnquiryRequest;
import com.genz.dto.response.ApiResponse;
import com.genz.dto.response.ContactEnquiryResponse;
import com.genz.service.ContactEnquiryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
@Tag(name = "Contact (Public)", description = "Submit general customer enquiries")
public class ContactController {

    private final ContactEnquiryService contactEnquiryService;

    @PostMapping
    @Operation(summary = "Submit a contact enquiry")
    public ResponseEntity<ApiResponse<ContactEnquiryResponse>> submit(@Valid @RequestBody ContactEnquiryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Enquiry sent.", contactEnquiryService.submit(request)));
    }
}
