package com.ecommerce.ecommerce.controller;

import com.ecommerce.ecommerce.dto.AuthDtos.UserProfileDto;
import com.ecommerce.ecommerce.dto.CatalogDtos.*;
import com.ecommerce.ecommerce.dto.OrderDtos.*;
import com.ecommerce.ecommerce.entity.User;
import com.ecommerce.ecommerce.exception.ApiException;
import com.ecommerce.ecommerce.repository.UserRepository;
import com.ecommerce.ecommerce.service.CatalogService;
import com.ecommerce.ecommerce.service.DtoMapper;
import com.ecommerce.ecommerce.service.FileStorageService;
import com.ecommerce.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final CatalogService catalogService;
    private final OrderService orderService;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public AdminController(
            CatalogService catalogService,
            OrderService orderService,
            UserRepository userRepository,
            FileStorageService fileStorageService
    ) {
        this.catalogService = catalogService;
        this.orderService = orderService;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/summary")
    public ResponseEntity<AdminDashboardSummaryDto> getSummary() {
        return ResponseEntity.ok(orderService.getAdminSummary());
    }

    // --- Products ---
    @GetMapping("/products")
    public ResponseEntity<List<ProductDto>> listAllProducts() {
        return ResponseEntity.ok(catalogService.getAllProductsForAdmin());
    }

    @PostMapping("/products")
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createProduct(request));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request
    ) {
        return ResponseEntity.ok(catalogService.updateProduct(id, request));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        catalogService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeImage(file);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/products/{id}/images")
    public ResponseEntity<ProductDto> uploadProductImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean primary
    ) {
        String url = fileStorageService.storeImage(file);
        return ResponseEntity.ok(catalogService.addProductImage(id, url, primary));
    }

    // --- Categories ---
    @PostMapping("/categories")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<CategoryDto> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request
    ) {
        return ResponseEntity.ok(catalogService.updateCategory(id, request));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        catalogService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    // --- Users ---
    @GetMapping("/users")
    public ResponseEntity<List<UserProfileDto>> listUsers() {
        return ResponseEntity.ok(
                userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                        .stream().map(DtoMapper::toUserProfileDto).toList()
        );
    }

    @PatchMapping("/users/{id}/toggle-active")
    public ResponseEntity<UserProfileDto> toggleUserActive(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        user.setActive(!user.isActive());
        return ResponseEntity.ok(DtoMapper.toUserProfileDto(userRepository.save(user)));
    }

    // --- Orders ---
    @GetMapping("/orders")
    public ResponseEntity<List<OrderDto>> listOrders() {
        return ResponseEntity.ok(orderService.getAllOrdersForAdmin());
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.status()));
    }
}

