package com.library.catalog.feature.author.entity;

import com.library.catalog.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "authors")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Author extends BaseEntity {

  @Column(nullable = false, length = 200)
  private String fullName;

  public static Author create(String fullName) {
    Author author = new Author();
    author.fullName = fullName;
    return author;
  }

  public void rename(String newFullName) {
    this.fullName = newFullName;
  }
}
