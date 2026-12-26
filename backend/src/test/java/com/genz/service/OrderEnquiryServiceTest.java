package com.genz.service;

import com.genz.dto.request.OrderEnquiryRequest;
import com.genz.dto.response.OrderEnquiryResponse;
import com.genz.entity.Customer;
import com.genz.entity.NotificationStatus;
import com.genz.entity.OrderEnquiry;
import com.genz.entity.Product;
import com.genz.entity.ProductCategory;
import com.genz.repository.OrderEnquiryRepository;
import com.genz.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderEnquiryServiceTest {

    @Mock
    private OrderEnquiryRepository orderEnquiryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private EmailNotificationService emailNotificationService;

    @Mock
    private ReferenceCodeGenerator referenceCodeGenerator;

    @InjectMocks
    private OrderEnquiryService orderEnquiryService;

    @Test
    void createOrderEnquiry_computesTotalFromDatabasePrice() {
        Product product = Product.builder()
                .id(5L)
                .productName("Studio Shirt")
                .category(ProductCategory.PREMIUM)
                .price(new BigDecimal("2000.00"))
                .active(true)
                .build();

        OrderEnquiryRequest request = OrderEnquiryRequest.builder()
                .customerName("Karthik")
                .mobileNumber("+919999988888")
                .email("karthik@example.com")
                .items(List.of(OrderEnquiryRequest.OrderItemRequest.builder()
                        .productId(5L)
                        .selectedSize("L")
                        .selectedColour("Obsidian Black")
                        .quantity(2)
                        .build()))
                .build();

        Customer customer = Customer.builder().id(2L).fullName("Karthik").email("karthik@example.com").mobileNumber("+919999988888").build();
        when(productRepository.findByIdAndActiveTrue(5L)).thenReturn(Optional.of(product));
        when(customerService.findOrCreate(any(), any(), any())).thenReturn(customer);
        when(referenceCodeGenerator.generate("GNZ-ORD")).thenReturn("GNZ-ORD-260101-XYZ999");
        when(orderEnquiryRepository.save(any(OrderEnquiry.class))).thenAnswer(inv -> inv.getArgument(0));
        when(emailNotificationService.sendOrderEnquiry(any(OrderEnquiry.class)))
                .thenReturn(new EmailNotificationService.MailResult(NotificationStatus.SENT, null));

        OrderEnquiryResponse response = orderEnquiryService.createOrderEnquiry(request);

        assertThat(response.getTotalEstimatedAmount()).isEqualByComparingTo("4000.00");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getNotificationStatus()).isEqualTo(NotificationStatus.SENT);
    }
}
