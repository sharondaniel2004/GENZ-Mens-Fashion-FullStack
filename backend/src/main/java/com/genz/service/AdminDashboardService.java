package com.genz.service;

import com.genz.dto.response.DashboardSummaryResponse;
import com.genz.entity.AppointmentStatus;
import com.genz.repository.AppointmentRepository;
import com.genz.repository.ContactEnquiryRepository;
import com.genz.repository.OrderEnquiryRepository;
import com.genz.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final ProductRepository productRepository;
    private final AppointmentRepository appointmentRepository;
    private final OrderEnquiryRepository orderEnquiryRepository;
    private final ContactEnquiryRepository contactEnquiryRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        return DashboardSummaryResponse.builder()
                .totalProducts(productRepository.count())
                .activeProducts(productRepository.countByActiveTrue())
                .totalAppointments(appointmentRepository.count())
                .pendingAppointments(appointmentRepository.countByStatus(AppointmentStatus.PENDING))
                .confirmedAppointments(appointmentRepository.countByStatus(AppointmentStatus.CONFIRMED))
                .totalOrderEnquiries(orderEnquiryRepository.count())
                .totalContactEnquiries(contactEnquiryRepository.count())
                .build();
    }
}
