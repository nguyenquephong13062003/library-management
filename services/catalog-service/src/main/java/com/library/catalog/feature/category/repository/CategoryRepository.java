package com.library.catalog.feature.category.repository;

import com.library.catalog.feature.category.entity.Category;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

  boolean existsByCode(String code);

  Page<Category> findByActive(boolean active, Pageable pageable);
}
