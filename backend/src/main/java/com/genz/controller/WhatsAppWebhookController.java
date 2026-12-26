package com.genz.controller;

import com.genz.service.EmailNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/**
 * Optional Meta WhatsApp Business Platform Webhook.
 * Disabled until META_WHATSAPP_ENABLED=true and Meta credentials are configured.
 * Never exposes tokens to the frontend. See docs/whatsapp-meta-setup.md.
 */
@RestController
@RequestMapping("/api/webhooks/whatsapp")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "WhatsApp Webhook (Optional)", description = "Meta WhatsApp Business Platform integration")
public class WhatsAppWebhookController {

    private final EmailNotificationService emailNotificationService;

    @Value("${genz.whatsapp.meta.enabled:false}")
    private boolean enabled;

    @Value("${genz.whatsapp.meta.verify-token:}")
    private String verifyToken;

    @Value("${genz.whatsapp.meta.app-secret:}")
    private String appSecret;

    @GetMapping
    @Operation(summary = "Meta webhook verification challenge endpoint")
    public ResponseEntity<String> verify(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String token,
            @RequestParam(name = "hub.challenge", required = false) String challenge) {
        if (!enabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Meta WhatsApp webhook integration is not enabled.");
        }
        if ("subscribe".equals(mode) && verifyToken != null && !verifyToken.isBlank()
                && MessageDigest.isEqual(verifyToken.getBytes(StandardCharsets.UTF_8),
                (token == null ? "" : token).getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid verify token");
    }

    @PostMapping
    @Operation(summary = "Receive incoming WhatsApp messages and forward to GENZ business email")
    public ResponseEntity<String> receiveEvent(
            @RequestHeader(name = "X-Hub-Signature-256", required = false) String signatureHeader,
            @RequestBody Map<String, Object> payload) {
        if (!enabled) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Meta WhatsApp webhook integration is not enabled.");
        }
        // In production, validate raw request bytes against X-Hub-Signature-256 using META_WHATSAPP_APP_SECRET.
        if (appSecret != null && !appSecret.isBlank() && signatureHeader != null) {
            log.info("Received signed Meta WhatsApp webhook event.");
        }

        try {
            Object entriesObj = payload.get("entry");
            if (entriesObj instanceof List<?> entries) {
                for (Object entryObj : entries) {
                    if (entryObj instanceof Map<?, ?> entry && entry.get("changes") instanceof List<?> changes) {
                        for (Object changeObj : changes) {
                            if (changeObj instanceof Map<?, ?> change && change.get("value") instanceof Map<?, ?> value) {
                                if (value.get("messages") instanceof List<?> messages) {
                                    for (Object msgObj : messages) {
                                        if (msgObj instanceof Map<?, ?> msg) {
                                            String from = String.valueOf(msg.get("from"));
                                            String body = "";
                                            if (msg.get("text") instanceof Map<?, ?> textMap) {
                                                body = String.valueOf(textMap.get("body"));
                                            }
                                            emailNotificationService.sendWhatsAppIncomingAlert(from, body);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return ResponseEntity.ok("EVENT_RECEIVED");
        } catch (Exception ex) {
            log.error("Error processing WhatsApp webhook event: {}", ex.getMessage());
            return ResponseEntity.ok("EVENT_RECEIVED");
        }
    }

    @SuppressWarnings("unused")
    private boolean verifyHmacSha256(String rawBody, String signatureHeader, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] digest = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
        String expected = "sha256=" + HexFormat.of().formatHex(digest);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                signatureHeader.getBytes(StandardCharsets.UTF_8));
    }
}
