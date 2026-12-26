package com.genz.service;

import com.genz.dto.request.ProductRequest;
import com.genz.dto.response.ProductResponse;
import com.genz.entity.Product;
import com.genz.entity.ProductCategory;
import com.genz.entity.ProductImage;
import com.genz.exception.BadRequestException;
import com.genz.exception.ResourceNotFoundException;
import com.genz.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final ProductRepository productRepository;

    @Value("${genz.uploads.dir:./uploads}")
    private String uploadDir;

    @Transactional(readOnly = true)
    public Page<ProductResponse> getActiveProducts(String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return productRepository.findByProductNameContainingIgnoreCaseAndActiveTrue(search.trim(), pageable)
                    .map(this::toResponse);
        }
        return productRepository.findByActiveTrue(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getActiveProductById(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getActiveProductsByCategory(ProductCategory category, Pageable pageable) {
        return productRepository.findByCategoryAndActiveTrue(category, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProductsForAdmin(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = Product.builder()
                .sku(blankToNull(request.getSku()))
                .productName(request.getProductName().trim())
                .description(request.getDescription().trim())
                .category(request.getCategory())
                .price(request.getPrice())
                .availableSizes(request.getAvailableSizes().trim())
                .availableColours(request.getAvailableColours().trim())
                .imageUrl(blankToNull(request.getImageUrl()))
                .sample(request.isSample())
                .active(request.isActive())
                .build();
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        product.setSku(blankToNull(request.getSku()));
        product.setProductName(request.getProductName().trim());
        product.setDescription(request.getDescription().trim());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setAvailableSizes(request.getAvailableSizes().trim());
        product.setAvailableColours(request.getAvailableColours().trim());
        product.setImageUrl(blankToNull(request.getImageUrl()));
        product.setSample(request.isSample());
        product.setActive(request.isActive());
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void deactivateOrDeleteProduct(Long id, boolean hardDelete) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        if (hardDelete) {
            productRepository.delete(product);
        } else {
            product.setActive(false);
            productRepository.save(product);
        }
    }

    @Transactional
    public ProductResponse uploadProductImage(Long productId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Image file is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new BadRequestException("Only JPEG, PNG, and WebP images are allowed");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        String ext = switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        String filename = "product-" + productId + "-" + UUID.randomUUID().toString().substring(0, 8) + ext;

        try {
            Path targetDir = Path.of(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(targetDir);
            Path targetFile = targetDir.resolve(filename).normalize();
            if (!targetFile.startsWith(targetDir)) {
                throw new BadRequestException("Invalid upload path");
            }
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BadRequestException("Could not store image file: " + ex.getMessage());
        }

        String publicUrl = "/uploads/" + filename;
        ProductImage image = ProductImage.builder()
                .product(product)
                .imageUrl(publicUrl)
                .altText(product.getProductName())
                .primaryImage(product.getImageUrl() == null || product.getImageUrl().isBlank())
                .sortOrder(product.getImages().size())
                .build();
        product.getImages().add(image);
        if (product.getImageUrl() == null || product.getImageUrl().isBlank() || product.isSample()) {
            product.setImageUrl(publicUrl);
            product.setSample(false);
        }
        return toResponse(productRepository.save(product));
    }

    public ProductResponse toResponse(Product p) {
        List<String> sizes = splitCsv(p.getAvailableSizes());
        List<String> colours = splitCsv(p.getAvailableColours());
        List<String> gallery = p.getImages().stream().map(ProductImage::getImageUrl).toList();
        return ProductResponse.builder()
                .id(p.getId())
                .sku(p.getSku())
                .productName(p.getProductName())
                .description(p.getDescription())
                .category(p.getCategory())
                .price(p.getPrice())
                .availableSizes(sizes)
                .availableColours(colours)
                .imageUrl(p.getImageUrl())
                .galleryImages(gallery)
                .sample(p.isSample())
                .active(p.isActive())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
