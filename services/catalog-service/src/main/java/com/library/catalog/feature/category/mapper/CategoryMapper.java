package com.library.catalog.feature.category.mapper;

import com.library.catalog.feature.category.dto.CategoryResponse;
import com.library.catalog.feature.category.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface CategoryMapper {

  @Mapping(target = "isActive", source = "active")
  CategoryResponse toResponse(Category category);
}
