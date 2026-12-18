package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.CartWishlistDtos.CartDto;
import com.ecommerce.ecommerce.dto.OrderDtos.*;
import com.ecommerce.ecommerce.entity.*;
import com.ecommerce.ecommerce.entity.enums.OrderStatus;
import com.ecommerce.ecommerce.entity.enums.PaymentMethod;
import com.ecommerce.ecommerce.entity.enums.PaymentStatus;
import com.ecommerce.ecommerce.exception.ApiException;
import com.ecommerce.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CartService cartService;
    private final AuthService authService;
    private final NotificationService notificationService;

    public OrderService(
            OrderRepository orderRepository,
            AddressRepository addressRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            CartService cartService,
            AuthService authService,
            NotificationService notificationService
    ) {
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.cartService = cartService;
        this.authService = authService;
        this.notificationService = notificationService;
    }

    @Transactional
    public OrderDto placeOrder(String email, CheckoutRequest request) {
        User user = authService.getByEmail(email);
        Cart cart = cartService.getOrCreateCart(user);

        if (cart.getItems().isEmpty()) {
            throw ApiException.badRequest("Your shopping bag is empty");
        }

        Address address = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> ApiException.notFound("Selected shipping address not found"));

        // Verify stock for every item first
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            if (!product.isActive()) {
                throw ApiException.badRequest(product.getName() + " is no longer available");
            }
            if (cartItem.getQuantity() > product.getStockQuantity()) {
                throw ApiException.badRequest("Insufficient stock for " + product.getName()
                        + " (Available: " + product.getStockQuantity() + ")");
            }
        }

        CartDto summary = DtoMapper.toCartDto(cart);

        BigDecimal discountedSubtotal = summary.subtotal().subtract(summary.discountTotal()).max(BigDecimal.ZERO);
        BigDecimal shippingFee = summary.shippingFee();
        String appliedPromo = null;
        BigDecimal promoDiscount = BigDecimal.ZERO;

        if (request.promoCode() != null && !request.promoCode().isBlank()) {
            String code = request.promoCode().trim().toUpperCase();
            switch (code) {
                case "SLIKK10", "SAVE10" -> {
                    appliedPromo = code;
                    promoDiscount = discountedSubtotal.multiply(BigDecimal.valueOf(0.10))
                            .setScale(2, RoundingMode.HALF_UP);
                }
                case "DROP200" -> {
                    if (discountedSubtotal.compareTo(BigDecimal.valueOf(999)) < 0) {
                        throw ApiException.badRequest("Promo code DROP200 requires a minimum order of ₹999");
                    }
                    appliedPromo = code;
                    promoDiscount = BigDecimal.valueOf(200).min(discountedSubtotal).setScale(2, RoundingMode.HALF_UP);
                }
                case "FREESHIP" -> {
                    appliedPromo = code;
                    shippingFee = BigDecimal.ZERO;
                }
                default -> throw ApiException.badRequest("Invalid promo code: " + code);
            }
        }

        BigDecimal finalTotal = discountedSubtotal.subtract(promoDiscount).max(BigDecimal.ZERO)
                .add(shippingFee).setScale(2, RoundingMode.HALF_UP);

        LocalDate today = LocalDate.now();
        LocalDate estimatedShippingDate = today.plusDays(1);
        LocalDate estimatedDeliveryDate = shippingFee.compareTo(BigDecimal.ZERO) == 0
                ? today.plusDays(3)
                : today.plusDays(4);

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setShippingAddress(address);
        order.setShippingAddressSnapshot(address.toFormattedSnapshot());
        order.setSubtotal(summary.subtotal());
        order.setDiscountTotal(summary.discountTotal());
        order.setShippingFee(shippingFee);
        order.setPromoCode(appliedPromo);
        order.setPromoDiscount(promoDiscount);
        order.setTotalAmount(finalTotal);
        order.setEstimatedShippingDate(estimatedShippingDate);
        order.setEstimatedDeliveryDate(estimatedDeliveryDate);
        order.setStatus(OrderStatus.PLACED);

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            String primaryImg = product.getImages().stream()
                    .filter(ProductImage::isPrimary)
                    .map(ProductImage::getImageUrl)
                    .findFirst()
                    .orElse(product.getImages().isEmpty() ? null : product.getImages().getFirst().getImageUrl());

            BigDecimal effectiveUnit = product.getEffectivePrice();
            BigDecimal lineTotal = effectiveUnit.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(product);
            oi.setProductName(product.getName());
            oi.setProductImage(primaryImg);
            oi.setSize(cartItem.getSize());
            oi.setColor(cartItem.getColor());
            oi.setQuantity(cartItem.getQuantity());
            oi.setUnitPrice(product.getPrice());
            oi.setDiscountPercent(product.getDiscountPercent());
            oi.setLineTotal(lineTotal);
            order.getItems().add(oi);
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(request.paymentMethod());
        payment.setAmount(order.getTotalAmount());
        if (request.paymentMethod() == PaymentMethod.COD) {
            payment.setPaymentStatus(PaymentStatus.PENDING);
            payment.setTransactionId("COD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        } else {
            payment.setPaymentStatus(PaymentStatus.PAID);
            String txnId = (request.transactionId() != null && !request.transactionId().isBlank())
                    ? request.transactionId().trim()
                    : "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
            payment.setTransactionId(txnId);
            payment.setPaidAt(Instant.now());
        }
        order.setPayment(payment);

        order = orderRepository.save(order);
        cartService.clearCart(cart);
        notificationService.notifyAdminNewOrder(order);
        return DtoMapper.toOrderDto(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getMyOrders(String email) {
        User user = authService.getByEmail(email);
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(DtoMapper::toOrderDto).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getOrderDetails(String email, Long orderId) {
        User user = authService.getByEmail(email);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("You cannot view this order");
        }
        return DtoMapper.toOrderDto(order);
    }

    @Transactional
    public OrderDto cancelMyOrder(String email, Long orderId) {
        User user = authService.getByEmail(email);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("You cannot cancel this order");
        }
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw ApiException.badRequest("Orders that are already shipped or delivered cannot be cancelled");
        }
        if (order.getStatus() != OrderStatus.CANCELLED) {
            restoreStock(order);
            order.setStatus(OrderStatus.CANCELLED);
            if (order.getPayment() != null && order.getPayment().getPaymentStatus() == PaymentStatus.PAID) {
                order.getPayment().setPaymentStatus(PaymentStatus.REFUNDED);
            }
            order = orderRepository.save(order);
        }
        return DtoMapper.toOrderDto(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrdersForAdmin() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(DtoMapper::toOrderDto).toList();
    }

    @Transactional
    public OrderDto updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (newStatus == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
            restoreStock(order);
            if (order.getPayment() != null && order.getPayment().getPaymentStatus() == PaymentStatus.PAID) {
                order.getPayment().setPaymentStatus(PaymentStatus.REFUNDED);
            }
        }
        if (newStatus == OrderStatus.DELIVERED && order.getPayment() != null
                && order.getPayment().getPaymentStatus() == PaymentStatus.PENDING) {
            order.getPayment().setPaymentStatus(PaymentStatus.PAID);
            order.getPayment().setPaidAt(Instant.now());
        }
        order.setStatus(newStatus);
        return DtoMapper.toOrderDto(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public AdminDashboardSummaryDto getAdminSummary() {
        List<Order> orders = orderRepository.findAll();
        BigDecimal revenue = orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AdminDashboardSummaryDto(
                userRepository.count(),
                productRepository.countByActiveTrue(),
                productRepository.countByStockQuantityLessThanEqualAndActiveTrue(5),
                categoryRepository.count(),
                orders.size(),
                revenue
        );
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }
    }

    private String generateOrderNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "SLK-" + date + "-" + suffix;
    }
}

