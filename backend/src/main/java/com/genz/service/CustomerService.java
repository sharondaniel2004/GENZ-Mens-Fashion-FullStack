package com.genz.service;

import com.genz.entity.Customer;
import com.genz.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public Customer findOrCreate(String fullName, String mobileNumber, String email) {
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedMobile = mobileNumber.trim();
        return customerRepository.findByEmailIgnoreCaseAndMobileNumber(normalizedEmail, normalizedMobile)
                .map(existing -> {
                    existing.setFullName(fullName.trim());
                    return customerRepository.save(existing);
                })
                .orElseGet(() -> customerRepository.save(Customer.builder()
                        .fullName(fullName.trim())
                        .mobileNumber(normalizedMobile)
                        .email(normalizedEmail)
                        .build()));
    }
}
