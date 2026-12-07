package com.ecommerce.ecommerce.repository;

import com.ecommerce.ecommerce.entity.Product;
import com.ecommerce.ecommerce.entity.enums.Gender;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlugAndActiveTrue(String slug);

    boolean existsBySlug(String slug);

    List<Product> findTop8ByActiveTrueAndFeaturedTrueOrderByCreatedAtDesc();

    List<Product> findTop8ByActiveTrueAndTrendingTrueOrderByCreatedAtDesc();

    @Query("""
            SELECT p FROM Product p
            JOIN p.category c
            WHERE p.active = true
              AND (:gender IS NULL OR p.gender = :gender OR p.gender = com.ecommerce.ecommerce.entity.enums.Gender.UNISEX)
              AND (:categorySlug IS NULL OR c.slug = :categorySlug)
              AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Product> searchCatalog(
            @Param("gender") Gender gender,
            @Param("categorySlug") String categorySlug,
            @Param("search") String search,
            Pageable pageable
    );

    long countByActiveTrue();
    long countByStockQuantityLessThanEqualAndActiveTrue(int threshold);
}

