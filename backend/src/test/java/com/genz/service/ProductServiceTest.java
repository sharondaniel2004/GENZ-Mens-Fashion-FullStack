package com.genz.service;

import com.genz.dto.request.ProductRequest;
import com.genz.dto.response.ProductResponse;
import com.genz.entity.Product;
import com.genz.entity.ProductCategory;
import com.genz.exception.ResourceNotFoundException;
import com.genz.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_savesAndSplitsSizesAndColours() {
        ProductRequest request = ProductRequest.builder()
                .sku("GNZ-TEST-01")
                .productName("Heavyweight Oversized Shirt")
                .description("Structured drop-shoulder shirt.")
                .category(ProductCategory.OVERSIZED)
                .price(new BigDecimal("1599.00"))
                .availableSizes("S, M, L, XL")
                .availableColours("Black, Off-White")
                .active(true)
                .build();

        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        ProductResponse response = productService.createProduct(request);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getAvailableSizes()).containsExactly("S", "M", "L", "XL");
        assertThat(response.getAvailableColours()).containsExactly("Black", "Off-White");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getActiveProductById_throwsWhenNotFound() {
        when(productRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getActiveProductById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
