package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.CartWishlistDtos.*;
import com.ecommerce.ecommerce.entity.Cart;
import com.ecommerce.ecommerce.entity.CartItem;
import com.ecommerce.ecommerce.entity.Product;
import com.ecommerce.ecommerce.entity.User;
import com.ecommerce.ecommerce.exception.ApiException;
import com.ecommerce.ecommerce.repository.CartItemRepository;
import com.ecommerce.ecommerce.repository.CartRepository;
import com.ecommerce.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final AuthService authService;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            AuthService authService
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.authService = authService;
    }

    @Transactional
    public CartDto getCart(String email) {
        User user = authService.getByEmail(email);
        Cart cart = getOrCreateCart(user);
        return DtoMapper.toCartDto(cart);
    }

    @Transactional
    public CartDto addToCart(String email, AddToCartRequest request) {
        User user = authService.getByEmail(email);
        Cart cart = getOrCreateCart(user);
        Product product = productRepository.findById(request.productId())
                .filter(Product::isActive)
                .orElseThrow(() -> ApiException.notFound("Product not found"));

        if (product.getStockQuantity() <= 0) {
            throw ApiException.badRequest("This product is currently out of stock");
        }

        String size = request.size().trim();
        String color = request.color().trim();

        CartItem item = cartItemRepository
                .findByCartIdAndProductIdAndSizeAndColor(cart.getId(), product.getId(), size, color)
                .orElse(null);

        int newQty = (item == null ? 0 : item.getQuantity()) + request.quantity();
        if (newQty > product.getStockQuantity()) {
            throw ApiException.badRequest("Only " + product.getStockQuantity() + " unit(s) available in stock");
        }

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setSize(size);
            item.setColor(color);
            item.setQuantity(request.quantity());
            cart.getItems().add(item);
        } else {
            item.setQuantity(newQty);
        }

        cart = cartRepository.save(cart);
        return DtoMapper.toCartDto(cart);
    }

    @Transactional
    public CartDto updateItemQuantity(String email, Long itemId, UpdateCartItemRequest request) {
        User user = authService.getByEmail(email);
        Cart cart = getOrCreateCart(user);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Cart item not found"));

        if (request.quantity() > item.getProduct().getStockQuantity()) {
            throw ApiException.badRequest("Only " + item.getProduct().getStockQuantity() + " unit(s) available in stock");
        }

        item.setQuantity(request.quantity());
        cart = cartRepository.save(cart);
        return DtoMapper.toCartDto(cart);
    }

    @Transactional
    public CartDto removeItem(String email, Long itemId) {
        User user = authService.getByEmail(email);
        Cart cart = getOrCreateCart(user);
        boolean removed = cart.getItems().removeIf(i -> i.getId().equals(itemId));
        if (!removed) {
            throw ApiException.notFound("Cart item not found");
        }
        cart = cartRepository.save(cart);
        return DtoMapper.toCartDto(cart);
    }

    @Transactional
    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public Cart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setUser(user);
                    return cartRepository.save(c);
                });
    }
}

