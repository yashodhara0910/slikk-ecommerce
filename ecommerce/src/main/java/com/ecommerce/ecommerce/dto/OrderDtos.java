package com.ecommerce.ecommerce.dto;

import com.ecommerce.ecommerce.entity.enums.OrderStatus;
import com.ecommerce.ecommerce.entity.enums.PaymentMethod;
import com.ecommerce.ecommerce.entity.enums.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class OrderDtos {

    public record AddressDto(
            Long id,
            String fullName,
            String phone,
            String streetLine1,
            String streetLine2,
            String city,
            String state,
            String postalCode,
            String country,
            boolean defaultAddress
    ) {}

    public record AddressRequest(
            @NotBlank(message = "Recipient name is required")
            @Size(max = 100)
            String fullName,

            @NotBlank(message = "Phone number is required")
            @Size(max = 20)
            String phone,

            @NotBlank(message = "Street address is required")
            @Size(max = 255)
            String streetLine1,

            @Size(max = 255)
            String streetLine2,

            @NotBlank(message = "City is required")
            @Size(max = 100)
            String city,

            @NotBlank(message = "State is required")
            @Size(max = 100)
            String state,

            @NotBlank(message = "Postal code is required")
            @Size(max = 20)
            String postalCode,

            @Size(max = 100)
            String country,

            boolean defaultAddress
    ) {}

    public record CheckoutRequest(
            @NotNull(message = "Shipping address is required")
            Long addressId,

            @NotNull(message = "Payment method is required")
            PaymentMethod paymentMethod,

            @Size(max = 30)
            String promoCode,

            @Size(max = 100)
            String transactionId
    ) {}

    public record OrderItemDto(
            Long id,
            Long productId,
            String productName,
            String productImage,
            String size,
            String color,
            int quantity,
            BigDecimal unitPrice,
            int discountPercent,
            BigDecimal lineTotal
    ) {}

    public record PaymentDto(
            Long id,
            PaymentMethod paymentMethod,
            PaymentStatus paymentStatus,
            BigDecimal amount,
            String transactionId,
            Instant paidAt
    ) {}

    public record OrderDto(
            Long id,
            String orderNumber,
            Long userId,
            String customerName,
            String customerEmail,
            String shippingAddressSnapshot,
            BigDecimal subtotal,
            BigDecimal discountTotal,
            BigDecimal shippingFee,
            String promoCode,
            BigDecimal promoDiscount,
            BigDecimal totalAmount,
            OrderStatus status,
            LocalDate estimatedShippingDate,
            LocalDate estimatedDeliveryDate,
            List<OrderItemDto> items,
            PaymentDto payment,
            Instant createdAt,
            Instant updatedAt
    ) {}

    public record UpdateOrderStatusRequest(
            @NotNull(message = "Order status is required")
            OrderStatus status
    ) {}

    public record AdminDashboardSummaryDto(
            long totalUsers,
            long totalProducts,
            long lowStockProducts,
            long totalCategories,
            long totalOrders,
            BigDecimal totalRevenue
    ) {}
}

