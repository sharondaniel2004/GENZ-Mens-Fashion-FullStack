package com.genz.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryResponse {
    private long totalProducts;
    private long activeProducts;
    private long totalAppointments;
    private long pendingAppointments;
    private long confirmedAppointments;
    private long totalOrderEnquiries;
    private long totalContactEnquiries;
}
