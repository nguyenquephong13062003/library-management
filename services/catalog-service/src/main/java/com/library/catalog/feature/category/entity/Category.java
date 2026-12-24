package com.library.catalog.feature.category.entity;

import com.library.catalog.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category extends BaseEntity {

  @Column(nullable = false, updatable = false, length = 50)
  private String code;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(nullable = false)
  private int sortOrder;

  @Column(name = "is_active", nullable = false)
  private boolean active;

  public static Category create(String code, String name, int sortOrder) {
    Category category = new Category();
    category.code = code;
    category.name = name;
    category.sortOrder = sortOrder;
    category.active = true;
    return category;
  }

  public void update(String newName, int newSortOrder, boolean newActive) {
    this.name = newName;
    this.sortOrder = newSortOrder;
    this.active = newActive;
  }
}
