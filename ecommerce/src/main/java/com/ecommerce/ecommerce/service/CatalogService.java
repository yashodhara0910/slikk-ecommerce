package com.ecommerce.ecommerce.service;

import com.ecommerce.ecommerce.dto.CatalogDtos.*;
import com.ecommerce.ecommerce.entity.Category;
import com.ecommerce.ecommerce.entity.Product;
import com.ecommerce.ecommerce.entity.ProductImage;
import com.ecommerce.ecommerce.entity.enums.Gender;
import com.ecommerce.ecommerce.exception.ApiException;
import com.ecommerce.ecommerce.repository.CategoryRepository;
import com.ecommerce.ecommerce.repository.ProductImageRepository;
import com.ecommerce.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CatalogService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;

    public CatalogService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            ProductImageRepository productImageRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories(Gender gender) {
        List<Category> categories = (gender == null)
                ? categoryRepository.findAllByOrderByNameAsc()
                : categoryRepository.findByGenderOrderByNameAsc(gender);
        return categories.stream()
                .map(c -> DtoMapper.toCategoryDto(c, c.getProducts().stream().filter(Product::isActive).count()))
                .toList();
    }

    @Transactional
    public CategoryDto createCategory(CategoryRequest request) {
        String baseSlug = toSlug(request.name() + "-" + request.gender().name().toLowerCase());
        String slug = uniqueCategorySlug(baseSlug);

        Category category = new Category();
        category.setName(request.name().trim());
        category.setSlug(slug);
        category.setGender(request.gender());
        category.setDescription(request.description());
        category.setImageUrl(request.imageUrl());
        category = categoryRepository.save(category);
        return DtoMapper.toCategoryDto(category, 0);
    }

    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Category not found"));
        category.setName(request.name().trim());
        category.setGender(request.gender());
        category.setDescription(request.description());
        category.setImageUrl(request.imageUrl());
        category = categoryRepository.save(category);
        return DtoMapper.toCategoryDto(category, category.getProducts().stream().filter(Product::isActive).count());
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Category not found"));
        if (!category.getProducts().isEmpty()) {
            throw ApiException.badRequest("Cannot delete a category that still has products");
        }
        categoryRepository.delete(category);
    }

    @Transactional(readOnly = true)
    public Page<ProductDto> searchProducts(
            Gender gender,
            String categorySlug,
            String search,
            String sortBy,
            int page,
            int size
    ) {
        Sort sort = switch (sortBy == null ? "newest" : sortBy.toLowerCase()) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "discount" -> Sort.by(Sort.Direction.DESC, "discountPercent");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), sort);
        String cleanCategory = (categorySlug != null && !categorySlug.isBlank()) ? categorySlug.trim() : null;
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        return productRepository.searchCatalog(gender, cleanCategory, cleanSearch, pageable)
                .map(DtoMapper::toProductDto);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getFeaturedProducts() {
        return productRepository.findTop8ByActiveTrueAndFeaturedTrueOrderByCreatedAtDesc()
                .stream().map(DtoMapper::toProductDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getTrendingProducts() {
        return productRepository.findTop8ByActiveTrueAndTrendingTrueOrderByCreatedAtDesc()
                .stream().map(DtoMapper::toProductDto).toList();
    }

    @Transactional(readOnly = true)
    public ProductDto getProductBySlug(String slug) {
        Product product = productRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        return DtoMapper.toProductDto(product);
    }

    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        return DtoMapper.toProductDto(product);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getAllProductsForAdmin() {
        return productRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream().map(DtoMapper::toProductDto).toList();
    }

    @Transactional
    public ProductDto createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> ApiException.notFound("Category not found"));

        Product product = new Product();
        product.setSlug(uniqueProductSlug(toSlug(request.name())));
        applyProductRequest(product, request, category);
        product = productRepository.save(product);
        syncProductImages(product, request.imageUrls());
        return DtoMapper.toProductDto(productRepository.save(product));
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> ApiException.notFound("Category not found"));

        applyProductRequest(product, request, category);
        if (request.imageUrls() != null) {
            syncProductImages(product, request.imageUrls());
        }
        return DtoMapper.toProductDto(productRepository.save(product));
    }

    @Transactional
    public ProductDto addProductImage(Long productId, String imageUrl, boolean makePrimary) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        if (makePrimary) {
            product.getImages().forEach(img -> img.setPrimary(false));
        }
        ProductImage img = new ProductImage();
        img.setProduct(product);
        img.setImageUrl(imageUrl);
        img.setAltText(product.getName());
        img.setPrimary(makePrimary || product.getImages().isEmpty());
        img.setDisplayOrder(product.getImages().size());
        product.getImages().add(img);
        return DtoMapper.toProductDto(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        product.setActive(false);
        productRepository.save(product);
    }

    private void applyProductRequest(Product product, ProductRequest request, Category category) {
        product.setName(request.name().trim());
        product.setBrand((request.brand() != null && !request.brand().isBlank()) ? request.brand().trim() : "SLIKK STUDIO");
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setDiscountPercent(request.discountPercent());
        product.setGender(request.gender());
        product.setCategory(category);
        product.setStockQuantity(request.stockQuantity());
        product.setSizes(request.sizes().trim());
        product.setColors(request.colors().trim());
        product.setMaterial(request.material());
        product.setFeatured(request.featured());
        product.setTrending(request.trending());
        product.setActive(request.active());
    }

    private void syncProductImages(Product product, List<String> imageUrls) {
        if (imageUrls == null) {
            return;
        }
        product.getImages().clear();
        int idx = 0;
        for (String url : imageUrls) {
            if (url == null || url.isBlank()) continue;
            ProductImage img = new ProductImage();
            img.setProduct(product);
            img.setImageUrl(url.trim());
            img.setAltText(product.getName());
            img.setPrimary(idx == 0);
            img.setDisplayOrder(idx);
            product.getImages().add(img);
            idx++;
        }
    }

    private String uniqueCategorySlug(String base) {
        String candidate = base;
        int i = 1;
        while (categoryRepository.existsBySlug(candidate)) {
            candidate = base + "-" + (++i);
        }
        return candidate;
    }

    private String uniqueProductSlug(String base) {
        String candidate = base;
        int i = 1;
        while (productRepository.existsBySlug(candidate)) {
            candidate = base + "-" + (++i);
        }
        return candidate;
    }

    private String toSlug(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return normalized.isEmpty() ? "item" : normalized;
    }
}

