package com.genz.dto.response;

import com.genz.entity.AppointmentStatus;
import com.genz.entity.NotificationStatus;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentResponse {
    private Long id;
    private String referenceCode;
    private String fullName;
    private String mobileNumber;
    private String email;
    private String serviceType;
    private String preferredShirtStyle;
    private String fabricPreference;
    private String collarPreference;
    private String sleevePreference;
    private String measurements;
    private LocalDate preferredDate;
    private String preferredTime;
    private String additionalRequirements;
    private AppointmentStatus status;
    private NotificationStatus notificationStatus;
    private String notificationError;
    private int notificationAttempts;
    private Instant createdAt;
    private Instant updatedAt;
}
