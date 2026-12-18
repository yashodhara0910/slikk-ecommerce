package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.AuthDtos.UserProfileDto;
import com.ecommerce.ecommerce.dto.CartWishlistDtos.CartDto;
import com.ecommerce.ecommerce.dto.CartWishlistDtos.CartItemDto;
import com.ecommerce.ecommerce.dto.CatalogDtos.CategoryDto;
import com.ecommerce.ecommerce.dto.CatalogDtos.ProductDto;
import com.ecommerce.ecommerce.dto.CatalogDtos.ProductImageDto;
import com.ecommerce.ecommerce.dto.OrderDtos.AddressDto;
import com.ecommerce.ecommerce.dto.OrderDtos.OrderDto;
import com.ecommerce.ecommerce.dto.OrderDtos.OrderItemDto;
import com.ecommerce.ecommerce.dto.OrderDtos.PaymentDto;
import com.ecommerce.ecommerce.entity.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

public final class DtoMapper {

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = BigDecimal.valueOf(1499);
    private static final BigDecimal STANDARD_SHIPPING_FEE = BigDecimal.valueOf(99);

    private DtoMapper() {}

    public static UserProfileDto toUserProfileDto(User user) {
        return new UserProfileDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }

    public static CategoryDto toCategoryDto(Category category, long productCount) {
        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getGender(),
                category.getDescription(),
                category.getImageUrl(),
                productCount
        );
    }

    public static ProductDto toProductDto(Product product) {
        List<ProductImageDto> images = product.getImages().stream()
                .map(img -> new ProductImageDto(
                        img.getId(),
                        img.getImageUrl(),
                        img.getAltText(),
                        img.isPrimary(),
                        img.getDisplayOrder()
                ))
                .toList();

        String primaryImageUrl = images.stream()
                .filter(ProductImageDto::primary)
                .map(ProductImageDto::imageUrl)
                .findFirst()
                .orElse(images.isEmpty() ? null : images.getFirst().imageUrl());

        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getBrand(),
                product.getDescription(),
                product.getPrice(),
                product.getDiscountPercent(),
                product.getEffectivePrice(),
                product.getGender(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCategory().getSlug(),
                product.getStockQuantity(),
                splitCsv(product.getSizes()),
                splitCsv(product.getColors()),
                product.getMaterial(),
                product.isFeatured(),
                product.isTrending(),
                product.isActive(),
                primaryImageUrl,
                images,
                product.getCreatedAt()
        );
    }

    public static CartDto toCartDto(Cart cart) {
        List<CartItemDto> itemDtos = cart.getItems().stream().map(item -> {
            Product p = item.getProduct();
            BigDecimal unitPrice = p.getPrice();
            BigDecimal effectiveUnit = p.getEffectivePrice();
            BigDecimal lineTotal = effectiveUnit.multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            String img = p.getImages().stream()
                    .filter(ProductImage::isPrimary)
                    .map(ProductImage::getImageUrl)
                    .findFirst()
                    .orElse(p.getImages().isEmpty() ? null : p.getImages().getFirst().getImageUrl());

            return new CartItemDto(
                    item.getId(),
                    p.getId(),
                    p.getName(),
                    p.getSlug(),
                    p.getBrand(),
                    img,
                    item.getSize(),
                    item.getColor(),
                    item.getQuantity(),
                    unitPrice,
                    p.getDiscountPercent(),
                    effectiveUnit,
                    lineTotal,
                    p.getStockQuantity()
            );
        }).toList();

        int totalItems = itemDtos.stream().mapToInt(CartItemDto::quantity).sum();
        BigDecimal subtotal = itemDtos.stream()
                .map(i -> i.unitPrice().multiply(BigDecimal.valueOf(i.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountedSubtotal = itemDtos.stream()
                .map(CartItemDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountTotal = subtotal.subtract(discountedSubtotal).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shippingFee = (discountedSubtotal.compareTo(BigDecimal.ZERO) == 0
                || discountedSubtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0)
                ? BigDecimal.ZERO
                : STANDARD_SHIPPING_FEE;
        BigDecimal totalAmount = discountedSubtotal.add(shippingFee).setScale(2, RoundingMode.HALF_UP);

        return new CartDto(cart.getId(), itemDtos, totalItems, subtotal, discountTotal, shippingFee, totalAmount);
    }

    public static AddressDto toAddressDto(Address address) {
        return new AddressDto(
                address.getId(),
                address.getFullName(),
                address.getPhone(),
                address.getStreetLine1(),
                address.getStreetLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.isDefaultAddress()
        );
    }

    public static OrderDto toOrderDto(Order order) {
        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(i -> new OrderItemDto(
                        i.getId(),
                        i.getProduct().getId(),
                        i.getProductName(),
                        i.getProductImage(),
                        i.getSize(),
                        i.getColor(),
                        i.getQuantity(),
                        i.getUnitPrice(),
                        i.getDiscountPercent(),
                        i.getLineTotal()
                ))
                .toList();

        Payment p = order.getPayment();
        PaymentDto paymentDto = p == null ? null : new PaymentDto(
                p.getId(),
                p.getPaymentMethod(),
                p.getPaymentStatus(),
                p.getAmount(),
                p.getTransactionId(),
                p.getPaidAt()
        );

        LocalDate baseDate = order.getCreatedAt() != null
                ? order.getCreatedAt().atZone(ZoneId.systemDefault()).toLocalDate()
                : LocalDate.now();
        LocalDate shippingDate = order.getEstimatedShippingDate() != null
                ? order.getEstimatedShippingDate()
                : baseDate.plusDays(1);
        LocalDate deliveryDate = order.getEstimatedDeliveryDate() != null
                ? order.getEstimatedDeliveryDate()
                : (order.getShippingFee().compareTo(BigDecimal.ZERO) == 0 ? baseDate.plusDays(3) : baseDate.plusDays(4));

        return new OrderDto(
                order.getId(),
                order.getOrderNumber(),
                order.getUser().getId(),
                order.getUser().getFullName(),
                order.getUser().getEmail(),
                order.getShippingAddressSnapshot(),
                order.getSubtotal(),
                order.getDiscountTotal(),
                order.getShippingFee(),
                order.getPromoCode(),
                order.getPromoDiscount() != null ? order.getPromoDiscount() : BigDecimal.ZERO,
                order.getTotalAmount(),
                order.getStatus(),
                shippingDate,
                deliveryDate,
                itemDtos,
                paymentDto,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private static List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}

