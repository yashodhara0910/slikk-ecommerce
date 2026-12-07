package com.ecommerce.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class CartWishlistDtos {

    public record CartItemDto(
            Long id,
            Long productId,
            String productName,
            String productSlug,
            String brand,
            String imageUrl,
            String size,
            String color,
            int quantity,
            BigDecimal unitPrice,
            int discountPercent,
            BigDecimal effectiveUnitPrice,
            BigDecimal lineTotal,
            int availableStock
    ) {}

    public record CartDto(
            Long id,
            List<CartItemDto> items,
            int totalItems,
            BigDecimal subtotal,
            BigDecimal discountTotal,
            BigDecimal shippingFee,
            BigDecimal totalAmount
    ) {}

    public record AddToCartRequest(
            @NotNull(message = "Product ID is required")
            Long productId,

            @NotBlank(message = "Please select a size")
            String size,

            @NotBlank(message = "Please select a color")
            String color,

            @Min(value = 1, message = "Quantity must be at least 1")
            int quantity
    ) {}

    public record UpdateCartItemRequest(
            @Min(value = 1, message = "Quantity must be at least 1")
            int quantity
    ) {}

    public record WishlistItemDto(
            Long id,
            CatalogDtos.ProductDto product,
            Instant addedAt
    ) {}
}

