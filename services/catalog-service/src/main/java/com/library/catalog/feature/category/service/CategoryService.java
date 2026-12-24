package com.library.catalog.feature.category.service;

import com.library.catalog.common.exception.BusinessException;
import com.library.catalog.common.persistence.PageQuery;
import com.library.catalog.common.security.AnyRole;
import com.library.catalog.common.security.StaffOnly;
import com.library.catalog.feature.category.dto.CategoryResponse;
import com.library.catalog.feature.category.dto.CreateCategoryRequest;
import com.library.catalog.feature.category.dto.UpdateCategoryRequest;
import com.library.catalog.feature.category.entity.Category;
import com.library.catalog.feature.category.exception.CategoryErrorCode;
import com.library.catalog.feature.category.mapper.CategoryMapper;
import com.library.catalog.feature.category.repository.CategoryRepository;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

  private static final Set<String> SORTABLE = Set.of("sortOrder", "name", "code");

  private final CategoryRepository categoryRepository;
  private final CategoryMapper categoryMapper;

  @AnyRole
  public Page<CategoryResponse> list(Boolean active, PageQuery page) {
    Pageable pageable = page.toPageable(SORTABLE, Sort.by("sortOrder", "name"));
    Page<Category> categories =
        active == null
            ? categoryRepository.findAll(pageable)
            : categoryRepository.findByActive(active, pageable);
    return categories.map(categoryMapper::toResponse);
  }

  @AnyRole
  public CategoryResponse getById(UUID id) {
    return categoryMapper.toResponse(find(id));
  }

  /** Unknown IDs are simply missing from the result. */
  @AnyRole
  public List<CategoryResponse> getAllById(Collection<UUID> ids) {
    return categoryRepository.findAllById(ids).stream().map(categoryMapper::toResponse).toList();
  }

  @StaffOnly
  @Transactional
  public CategoryResponse create(CreateCategoryRequest request) {
    if (categoryRepository.existsByCode(request.code())) {
      throw new BusinessException(CategoryErrorCode.CATEGORY_CODE_EXISTS);
    }
    Category category = Category.create(request.code(), request.name(), request.sortOrder());
    return categoryMapper.toResponse(categoryRepository.save(category));
  }

  @StaffOnly
  @Transactional
  public CategoryResponse update(UUID id, UpdateCategoryRequest request) {
    Category category = find(id);
    category.requireVersion(request.version());
    category.update(request.name(), request.sortOrder(), request.isActive());
    return categoryMapper.toResponse(categoryRepository.saveAndFlush(category));
  }

  private Category find(UUID id) {
    return categoryRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(CategoryErrorCode.CATEGORY_NOT_FOUND));
  }
}
