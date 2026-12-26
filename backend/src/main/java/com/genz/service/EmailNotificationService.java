package com.genz.service;

import com.genz.entity.Appointment;
import com.genz.entity.ContactEnquiry;
import com.genz.entity.NotificationStatus;
import com.genz.entity.OrderEnquiry;
import com.genz.entity.OrderEnquiryItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Handles SMTP email delivery for GENZ business notifications.
 * Never swallows errors silently or falsely reports SENT when delivery fails.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${genz.business.email:sharondaniel24@gmail.com}")
    private String businessEmail;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    public record MailResult(NotificationStatus status, String errorMessage) {}

    public boolean isSmtpConfigured() {
        return mailUsername != null && !mailUsername.isBlank()
                && mailPassword != null && !mailPassword.isBlank();
    }

    public MailResult sendAppointmentRequest(Appointment a) {
        String subject = "New GENZ Appointment Request — " + a.getFullName();
        String body = """
                New Custom Stitching Appointment Request

                Reference: %s
                Current Status: %s

                Customer Name: %s
                Mobile Number: %s
                Email: %s

                Service Requested: %s
                Preferred Shirt Style: %s
                Fabric Preference: %s
                Collar Preference: %s
                Sleeve Preference: %s
                Appointment Date: %s
                Appointment Time: %s

                Measurements:
                %s

                Additional Requirements:
                %s
                """.formatted(
                a.getReferenceCode(),
                a.getStatus(),
                a.getFullName(),
                a.getMobileNumber(),
                a.getEmail(),
                a.getServiceType(),
                a.getPreferredShirtStyle(),
                safe(a.getFabricPreference()),
                safe(a.getCollarPreference()),
                safe(a.getSleevePreference()),
                a.getPreferredDate(),
                a.getPreferredTime(),
                safe(a.getMeasurements()),
                safe(a.getAdditionalRequirements())
        );
        return send(businessEmail, subject, body);
    }

    public MailResult sendAppointmentStatusUpdate(Appointment a) {
        String subject = "GENZ Appointment Update (" + a.getReferenceCode() + ") — " + a.getStatus();
        String body = """
                Hello %s,

                Your GENZ custom stitching appointment (%s) has been updated to: %s.

                Preferred Date: %s
                Preferred Time: %s
                Style: %s

                If you have questions, reply to %s or message us on WhatsApp: +91 8248073438.

                — GENZ, Coimbatore
                """.formatted(
                a.getFullName(),
                a.getReferenceCode(),
                a.getStatus(),
                a.getPreferredDate(),
                a.getPreferredTime(),
                a.getPreferredShirtStyle(),
                businessEmail
        );
        return send(a.getEmail(), subject, body);
    }

    public MailResult sendOrderEnquiry(OrderEnquiry order) {
        StringBuilder itemsText = new StringBuilder();
        for (OrderEnquiryItem item : order.getItems()) {
            itemsText.append(String.format("- %s | Size: %s | Colour: %s | Qty: %d | Unit: INR %s | Line: INR %s%n",
                    item.getProductNameSnapshot(),
                    item.getSelectedSize(),
                    item.getSelectedColour(),
                    item.getQuantity(),
                    item.getUnitPriceSnapshot(),
                    item.getLineTotal()));
        }

        String subject = "New GENZ Order Enquiry — " + order.getCustomerName() + " (" + order.getReferenceCode() + ")";
        String body = """
                New GENZ Product Order Enquiry

                Reference: %s
                Status: %s

                Customer Name: %s
                Mobile Number: %s
                Email: %s

                Selected Items:
                %s
                Estimated Total: INR %s

                Notes:
                %s
                """.formatted(
                order.getReferenceCode(),
                order.getStatus(),
                order.getCustomerName(),
                order.getMobileNumber(),
                order.getEmail(),
                itemsText,
                order.getTotalEstimatedAmount(),
                safe(order.getNotes())
        );
        return send(businessEmail, subject, body);
    }

    public MailResult sendContactEnquiry(ContactEnquiry contact) {
        String subject = "New GENZ Contact Enquiry — " + contact.getSubject();
        String body = """
                New Contact Enquiry

                Reference: %s
                Name: %s
                Mobile: %s
                Email: %s
                Subject: %s

                Message:
                %s
                """.formatted(
                contact.getReferenceCode(),
                contact.getFullName(),
                safe(contact.getMobileNumber()),
                contact.getEmail(),
                contact.getSubject(),
                contact.getMessage()
        );
        return send(businessEmail, subject, body);
    }

    public MailResult sendWhatsAppIncomingAlert(String senderNumber, String messageBody) {
        String subject = "Incoming GENZ WhatsApp Message — " + senderNumber;
        String body = """
                Incoming message received via Meta WhatsApp Business Platform.

                From: %s
                Message:
                %s
                """.formatted(senderNumber, safe(messageBody));
        return send(businessEmail, subject, body);
    }

    private MailResult send(String to, String subject, String body) {
        if (!isSmtpConfigured()) {
            log.warn("SMTP credentials not configured (MAIL_USERNAME / MAIL_PASSWORD). Skipping email to {}", to);
            return new MailResult(NotificationStatus.SKIPPED_UNCONFIGURED,
                    "SMTP credentials are not configured in environment variables.");
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailUsername);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            return new MailResult(NotificationStatus.SENT, null);
        } catch (MailException ex) {
            log.error("Failed to send email to {}: {}", to, ex.getMessage());
            String msg = ex.getMessage() == null ? "Mail delivery failed" : ex.getMessage();
            if (msg.length() > 480) {
                msg = msg.substring(0, 480);
            }
            return new MailResult(NotificationStatus.FAILED, msg);
        }
    }

    private String safe(String value) {
        return (value == null || value.isBlank()) ? "Not provided" : value;
    }
}
