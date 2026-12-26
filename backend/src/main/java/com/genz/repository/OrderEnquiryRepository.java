package com.genz.repository;

import com.genz.entity.OrderEnquiry;
import com.genz.entity.OrderEnquiryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderEnquiryRepository extends JpaRepository<OrderEnquiry, Long> {
    Optional<OrderEnquiry> findByIdempotencyKey(String idempotencyKey);
    Page<OrderEnquiry> findByStatus(OrderEnquiryStatus status, Pageable pageable);
}
