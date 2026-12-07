package com.ecommerce.ecommerce.dto;

import com.ecommerce.ecommerce.entity.enums.Gender;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class CatalogDtos {

    public record CategoryDto(
            Long id,
            String name,
            String slug,
            Gender gender,
            String description,
            String imageUrl,
            long productCount
    ) {}

    public record CategoryRequest(
            @NotBlank(message = "Category name is required")
            @Size(max = 100)
            String name,

            @NotNull(message = "Gender is required")
            Gender gender,

            String description,
            String imageUrl
    ) {}

    public record ProductImageDto(
            Long id,
            String imageUrl,
            String altText,
            boolean primary,
            int displayOrder
    ) {}

    public record ProductDto(
            Long id,
            String name,
            String slug,
            String brand,
            String description,
            BigDecimal price,
            int discountPercent,
            BigDecimal effectivePrice,
            Gender gender,
            Long categoryId,
            String categoryName,
            String categorySlug,
            int stockQuantity,
            List<String> sizes,
            List<String> colors,
            String material,
            boolean featured,
            boolean trending,
            boolean active,
            String primaryImageUrl,
            List<ProductImageDto> images,
            Instant createdAt
    ) {}

    public record ProductRequest(
            @NotBlank(message = "Product name is required")
            @Size(max = 200)
            String name,

            @Size(max = 100)
            String brand,

            String description,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "0.01", message = "Price must be greater than 0")
            BigDecimal price,

            @Min(value = 0, message = "Discount cannot be negative")
            @Max(value = 90, message = "Discount cannot exceed 90%")
            int discountPercent,

            @NotNull(message = "Gender is required")
            Gender gender,

            @NotNull(message = "Category is required")
            Long categoryId,

            @Min(value = 0, message = "Stock cannot be negative")
            int stockQuantity,

            @NotBlank(message = "At least one size is required")
            String sizes,

            @NotBlank(message = "At least one color is required")
            String colors,

            String material,
            boolean featured,
            boolean trending,
            boolean active,
            List<String> imageUrls
    ) {}
}

