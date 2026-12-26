package com.genz.service;

import com.genz.dto.request.AppointmentRequest;
import com.genz.dto.response.AppointmentResponse;
import com.genz.entity.Appointment;
import com.genz.entity.AppointmentStatus;
import com.genz.entity.Customer;
import com.genz.entity.NotificationStatus;
import com.genz.exception.BadRequestException;
import com.genz.repository.AppointmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private EmailNotificationService emailNotificationService;

    @Mock
    private ReferenceCodeGenerator referenceCodeGenerator;

    @InjectMocks
    private AppointmentService appointmentService;

    @Test
    void createAppointment_rejectsPastDate() {
        AppointmentRequest request = AppointmentRequest.builder()
                .fullName("Arjun Kumar")
                .mobileNumber("+919876543210")
                .email("arjun@example.com")
                .preferredShirtStyle("Oversized")
                .preferredDate(LocalDate.now().minusDays(1))
                .preferredTime("11:00 AM")
                .build();

        assertThatThrownBy(() -> appointmentService.createAppointment(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("past");
    }

    @Test
    void createAppointment_preservesRecordWhenEmailFails() {
        AppointmentRequest request = AppointmentRequest.builder()
                .idempotencyKey("idem-123")
                .fullName("Arjun Kumar")
                .mobileNumber("+919876543210")
                .email("arjun@example.com")
                .preferredShirtStyle("Custom Fit")
                .preferredDate(LocalDate.now().plusDays(2))
                .preferredTime("03:00 PM")
                .build();

        Customer customer = Customer.builder().id(1L).fullName("Arjun Kumar").email("arjun@example.com").mobileNumber("+919876543210").build();
        when(appointmentRepository.findByIdempotencyKey("idem-123")).thenReturn(Optional.empty());
        when(customerService.findOrCreate(any(), any(), any())).thenReturn(customer);
        when(referenceCodeGenerator.generate("GNZ-APT")).thenReturn("GNZ-APT-260101-ABC123");
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));
        when(emailNotificationService.sendAppointmentRequest(any(Appointment.class)))
                .thenReturn(new EmailNotificationService.MailResult(NotificationStatus.FAILED, "SMTP timeout"));

        AppointmentResponse response = appointmentService.createAppointment(request);

        assertThat(response.getStatus()).isEqualTo(AppointmentStatus.PENDING);
        assertThat(response.getNotificationStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(response.getNotificationError()).contains("SMTP timeout");
        assertThat(response.getNotificationAttempts()).isEqualTo(1);
    }
}
