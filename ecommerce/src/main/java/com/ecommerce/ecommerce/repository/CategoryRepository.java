package com.ecommerce.ecommerce.repository;

import com.ecommerce.ecommerce.entity.Category;
import com.ecommerce.ecommerce.entity.enums.Gender;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<Category> findByGenderOrderByNameAsc(Gender gender);
    List<Category> findAllByOrderByNameAsc();
}

