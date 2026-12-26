package com.genz.repository;

import com.genz.entity.Appointment;
import com.genz.entity.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    Optional<Appointment> findByIdempotencyKey(String idempotencyKey);
    long countByStatus(AppointmentStatus status);

    @Query("""
        SELECT a FROM Appointment a
        WHERE (:status IS NULL OR a.status = :status)
          AND (:q IS NULL OR :q = '' OR
               LOWER(a.fullName) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(a.email) LIKE LOWER(CONCAT('%', :q, '%')) OR
               a.mobileNumber LIKE CONCAT('%', :q, '%') OR
               LOWER(a.referenceCode) LIKE LOWER(CONCAT('%', :q, '%')))
        """)
    Page<Appointment> search(@Param("status") AppointmentStatus status,
                             @Param("q") String query,
                             Pageable pageable);
}
