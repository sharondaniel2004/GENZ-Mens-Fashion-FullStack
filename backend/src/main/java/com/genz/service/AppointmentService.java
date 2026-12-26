package com.genz.service;

import com.genz.dto.request.AppointmentRequest;
import com.genz.dto.response.AppointmentResponse;
import com.genz.entity.Appointment;
import com.genz.entity.AppointmentStatus;
import com.genz.entity.Customer;
import com.genz.entity.NotificationStatus;
import com.genz.exception.BadRequestException;
import com.genz.exception.ResourceNotFoundException;
import com.genz.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerService customerService;
    private final EmailNotificationService emailNotificationService;
    private final ReferenceCodeGenerator referenceCodeGenerator;

    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request) {
        if (request.getPreferredDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Appointment date cannot be in the past");
        }

        // Idempotency check prevents duplicate appointments if a customer retries after a mail failure
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            var existingOpt = appointmentRepository.findByIdempotencyKey(request.getIdempotencyKey().trim());
            if (existingOpt.isPresent()) {
                return toResponse(existingOpt.get());
            }
        }

        Customer customer = customerService.findOrCreate(
                request.getFullName(), request.getMobileNumber(), request.getEmail());

        Appointment appointment = Appointment.builder()
                .referenceCode(referenceCodeGenerator.generate("GNZ-APT"))
                .idempotencyKey(blankToNull(request.getIdempotencyKey()))
                .customer(customer)
                .fullName(request.getFullName().trim())
                .mobileNumber(request.getMobileNumber().trim())
                .email(request.getEmail().trim().toLowerCase())
                .serviceType(request.getServiceType() == null || request.getServiceType().isBlank()
                        ? "Custom Stitching Consultation" : request.getServiceType().trim())
                .preferredShirtStyle(request.getPreferredShirtStyle().trim())
                .fabricPreference(blankToNull(request.getFabricPreference()))
                .collarPreference(blankToNull(request.getCollarPreference()))
                .sleevePreference(blankToNull(request.getSleevePreference()))
                .measurements(blankToNull(request.getMeasurements()))
                .preferredDate(request.getPreferredDate())
                .preferredTime(request.getPreferredTime().trim())
                .additionalRequirements(blankToNull(request.getAdditionalRequirements()))
                .status(AppointmentStatus.PENDING)
                .notificationStatus(NotificationStatus.PENDING)
                .build();

        appointment = appointmentRepository.save(appointment);
        dispatchBusinessEmail(appointment);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> searchAppointments(AppointmentStatus status, String query, Pageable pageable) {
        return appointmentRepository.search(status, query, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getById(Long id) {
        Appointment a = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
        return toResponse(a);
    }

    @Transactional
    public AppointmentResponse updateStatus(Long id, AppointmentStatus newStatus) {
        Appointment a = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
        a.setStatus(newStatus);
        a = appointmentRepository.save(a);

        // Best-effort customer notification; never fails status update if SMTP isn't configured
        EmailNotificationService.MailResult result = emailNotificationService.sendAppointmentStatusUpdate(a);
        if (result.status() == NotificationStatus.FAILED) {
            a.setNotificationError(result.errorMessage());
            appointmentRepository.save(a);
        }
        return toResponse(a);
    }

    @Transactional
    public AppointmentResponse retryEmailNotification(Long id) {
        Appointment a = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
        dispatchBusinessEmail(a);
        return toResponse(appointmentRepository.save(a));
    }

    private void dispatchBusinessEmail(Appointment appointment) {
        EmailNotificationService.MailResult result = emailNotificationService.sendAppointmentRequest(appointment);
        appointment.setNotificationStatus(result.status());
        appointment.setNotificationError(result.errorMessage());
        appointment.setNotificationAttempts(appointment.getNotificationAttempts() + 1);
        appointment.setLastNotificationAttemptAt(Instant.now());
    }

    private AppointmentResponse toResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .referenceCode(a.getReferenceCode())
                .fullName(a.getFullName())
                .mobileNumber(a.getMobileNumber())
                .email(a.getEmail())
                .serviceType(a.getServiceType())
                .preferredShirtStyle(a.getPreferredShirtStyle())
                .fabricPreference(a.getFabricPreference())
                .collarPreference(a.getCollarPreference())
                .sleevePreference(a.getSleevePreference())
                .measurements(a.getMeasurements())
                .preferredDate(a.getPreferredDate())
                .preferredTime(a.getPreferredTime())
                .additionalRequirements(a.getAdditionalRequirements())
                .status(a.getStatus())
                .notificationStatus(a.getNotificationStatus())
                .notificationError(a.getNotificationError())
                .notificationAttempts(a.getNotificationAttempts())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
