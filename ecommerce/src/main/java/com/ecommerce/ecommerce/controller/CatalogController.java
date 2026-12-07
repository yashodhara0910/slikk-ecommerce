package com.ecommerce.ecommerce.controller;

import com.ecommerce.ecommerce.dto.CatalogDtos.CategoryDto;
import com.ecommerce.ecommerce.dto.CatalogDtos.ProductDto;
import com.ecommerce.ecommerce.entity.enums.Gender;
import com.ecommerce.ecommerce.service.CatalogService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDto>> getCategories(@RequestParam(required = false) Gender gender) {
        return ResponseEntity.ok(catalogService.getAllCategories(gender));
    }

    @GetMapping("/products")
    public ResponseEntity<Page<ProductDto>> searchProducts(
            @RequestParam(required = false) Gender gender,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "16") int size
    ) {
        return ResponseEntity.ok(catalogService.searchProducts(gender, category, q, sort, page, size));
    }

    @GetMapping("/products/featured")
    public ResponseEntity<List<ProductDto>> getFeatured() {
        return ResponseEntity.ok(catalogService.getFeaturedProducts());
    }

    @GetMapping("/products/trending")
    public ResponseEntity<List<ProductDto>> getTrending() {
        return ResponseEntity.ok(catalogService.getTrendingProducts());
    }

    @GetMapping("/products/{slug}")
    public ResponseEntity<ProductDto> getProductBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(catalogService.getProductBySlug(slug));
    }
}

