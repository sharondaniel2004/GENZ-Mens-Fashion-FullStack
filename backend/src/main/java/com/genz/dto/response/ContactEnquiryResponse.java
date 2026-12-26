package com.genz.dto.response;

import com.genz.entity.NotificationStatus;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactEnquiryResponse {
    private Long id;
    private String referenceCode;
    private String fullName;
    private String mobileNumber;
    private String email;
    private String subject;
    private String message;
    private NotificationStatus notificationStatus;
    private Instant createdAt;
}
