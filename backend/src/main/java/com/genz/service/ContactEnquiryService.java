package com.genz.service;

import com.genz.dto.request.ContactEnquiryRequest;
import com.genz.dto.response.ContactEnquiryResponse;
import com.genz.entity.ContactEnquiry;
import com.genz.repository.ContactEnquiryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ContactEnquiryService {

    private final ContactEnquiryRepository contactEnquiryRepository;
    private final EmailNotificationService emailNotificationService;
    private final ReferenceCodeGenerator referenceCodeGenerator;

    @Transactional
    public ContactEnquiryResponse submit(ContactEnquiryRequest request) {
        ContactEnquiry contact = ContactEnquiry.builder()
                .referenceCode(referenceCodeGenerator.generate("GNZ-MSG"))
                .fullName(request.getFullName().trim())
                .mobileNumber(request.getMobileNumber() == null ? null : request.getMobileNumber().trim())
                .email(request.getEmail().trim().toLowerCase())
                .subject(request.getSubject().trim())
                .message(request.getMessage().trim())
                .build();
        contact = contactEnquiryRepository.save(contact);

        EmailNotificationService.MailResult result = emailNotificationService.sendContactEnquiry(contact);
        contact.setNotificationStatus(result.status());
        contact.setNotificationError(result.errorMessage());
        contact.setNotificationAttempts(1);
        contact.setLastNotificationAttemptAt(Instant.now());

        return toResponse(contactEnquiryRepository.save(contact));
    }

    @Transactional(readOnly = true)
    public Page<ContactEnquiryResponse> listAll(Pageable pageable) {
        return contactEnquiryRepository.findAll(pageable).map(this::toResponse);
    }

    private ContactEnquiryResponse toResponse(ContactEnquiry c) {
        return ContactEnquiryResponse.builder()
                .id(c.getId())
                .referenceCode(c.getReferenceCode())
                .fullName(c.getFullName())
                .mobileNumber(c.getMobileNumber())
                .email(c.getEmail())
                .subject(c.getSubject())
                .message(c.getMessage())
                .notificationStatus(c.getNotificationStatus())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
