package com.genz.repository;

import com.genz.entity.ContactEnquiry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactEnquiryRepository extends JpaRepository<ContactEnquiry, Long> {
}
