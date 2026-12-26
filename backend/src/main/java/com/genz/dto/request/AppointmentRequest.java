package com.genz.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentRequest {

    @Size(max = 80)
    private String idempotencyKey;

    @NotBlank(message = "Full name is required")
    @Size(max = 120)
    private String fullName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[+]?[0-9\s-]{10,16}$", message = "Enter a valid mobile number")
    private String mobileNumber;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 160)
    private String email;

    @Size(max = 80)
    private String serviceType;

    @NotBlank(message = "Preferred shirt style is required")
    @Size(max = 80)
    private String preferredShirtStyle;

    @Size(max = 100)
    private String fabricPreference;

    @Size(max = 80)
    private String collarPreference;

    @Size(max = 80)
    private String sleevePreference;

    @Size(max = 1500)
    private String measurements;

    @NotNull(message = "Preferred appointment date is required")
    @FutureOrPresent(message = "Appointment date cannot be in the past")
    private LocalDate preferredDate;

    @NotBlank(message = "Preferred time slot is required")
    @Size(max = 40)
    private String preferredTime;

    @Size(max = 1500)
    private String additionalRequirements;
}
