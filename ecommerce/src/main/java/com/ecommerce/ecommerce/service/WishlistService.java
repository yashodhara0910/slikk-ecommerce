package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.CartWishlistDtos.WishlistItemDto;
import com.ecommerce.ecommerce.entity.Product;
import com.ecommerce.ecommerce.entity.User;
import com.ecommerce.ecommerce.entity.WishlistItem;
import com.ecommerce.ecommerce.exception.ApiException;
import com.ecommerce.ecommerce.repository.ProductRepository;
import com.ecommerce.ecommerce.repository.WishlistItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final AuthService authService;

    public WishlistService(
            WishlistItemRepository wishlistRepository,
            ProductRepository productRepository,
            AuthService authService
    ) {
        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<WishlistItemDto> getWishlist(String email) {
        User user = authService.getByEmail(email);
        return wishlistRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(w -> new WishlistItemDto(w.getId(), DtoMapper.toProductDto(w.getProduct()), w.getCreatedAt()))
                .toList();
    }

    @Transactional
    public Map<String, Object> toggleWishlist(String email, Long productId) {
        User user = authService.getByEmail(email);
        Product product = productRepository.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> ApiException.notFound("Product not found"));

        var existing = wishlistRepository.findByUserIdAndProductId(user.getId(), productId);
        if (existing.isPresent()) {
            wishlistRepository.delete(existing.get());
            return Map.of("wishlisted", false, "productId", productId);
        }

        WishlistItem item = new WishlistItem();
        item.setUser(user);
        item.setProduct(product);
        wishlistRepository.save(item);
        return Map.of("wishlisted", true, "productId", productId);
    }

    @Transactional
    public void removeFromWishlist(String email, Long productId) {
        User user = authService.getByEmail(email);
        wishlistRepository.deleteByUserIdAndProductId(user.getId(), productId);
    }
}

