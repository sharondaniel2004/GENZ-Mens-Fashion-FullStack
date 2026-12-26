package com.genz.repository;

import com.genz.entity.Product;
import com.genz.entity.ProductCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByActiveTrue(Pageable pageable);
    Page<Product> findByCategoryAndActiveTrue(ProductCategory category, Pageable pageable);
    Optional<Product> findByIdAndActiveTrue(Long id);
    Page<Product> findByProductNameContainingIgnoreCaseAndActiveTrue(String query, Pageable pageable);
    long countByActiveTrue();
}
