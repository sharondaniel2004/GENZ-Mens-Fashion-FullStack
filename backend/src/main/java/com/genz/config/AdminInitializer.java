package com.genz.config;

import com.genz.entity.Admin;
import com.genz.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the initial admin user ONLY if GENZ_ADMIN_EMAIL and GENZ_ADMIN_PASSWORD
 * are explicitly provided via environment variables and no account exists for that email.
 * Passwords are always hashed with BCrypt before persisting.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AdminInitializer implements ApplicationRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${genz.security.admin.bootstrap-email:}")
    private String adminEmail;

    @Value("${genz.security.admin.bootstrap-password:}")
    private String adminPassword;

    @Value("${genz.security.admin.bootstrap-name:GENZ Administrator}")
    private String adminName;

    @Override
    public void run(ApplicationArguments args) {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            log.info("Admin bootstrap skipped (GENZ_ADMIN_EMAIL / GENZ_ADMIN_PASSWORD not set).");
            return;
        }
        if (adminRepository.existsByEmailIgnoreCase(adminEmail.trim())) {
            log.info("Admin account already exists for configured email.");
            return;
        }
        Admin admin = Admin.builder()
                .fullName(adminName)
                .email(adminEmail.trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role("ROLE_ADMIN")
                .active(true)
                .build();
        adminRepository.save(admin);
        log.info("Initial GENZ admin account created for {}", admin.getEmail());
    }
}
