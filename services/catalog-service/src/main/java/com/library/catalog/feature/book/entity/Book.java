package com.library.catalog.feature.book.entity;

import com.library.catalog.common.exception.BusinessException;
import com.library.catalog.common.persistence.BaseEntity;
import com.library.catalog.feature.book.exception.BookErrorCode;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "books")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book extends BaseEntity {

  @Column(nullable = false, length = 300)
  private String title;

  @Column(length = 13)
  private String isbn;

  @Column(length = 200)
  private String publisher;

  private Integer publishedYear;

  @Column(columnDefinition = "text")
  private String description;

  @Column(name = "is_active", nullable = false)
  private boolean active;

  // IDs only: authors and categories belong to other features.
  @ElementCollection
  @CollectionTable(name = "books_authors", joinColumns = @JoinColumn(name = "book_id"))
  @Column(name = "author_id", nullable = false)
  private Set<UUID> authorIds = new HashSet<>();

  @ElementCollection
  @CollectionTable(name = "books_categories", joinColumns = @JoinColumn(name = "book_id"))
  @Column(name = "category_id", nullable = false)
  private Set<UUID> categoryIds = new HashSet<>();

  public static Book create(BookDetails details) {
    Book book = new Book();
    book.active = true;
    book.changeDetails(details);
    return book;
  }

  public void changeDetails(BookDetails details) {
    this.title = details.title();
    this.isbn = details.isbn();
    this.publisher = details.publisher();
    this.publishedYear = details.publishedYear();
    this.description = details.description();
    replace(authorIds, details.authorIds());
    replace(categoryIds, details.categoryIds());
  }

  public void deactivate() {
    if (!active) {
      throw new BusinessException(BookErrorCode.BOOK_ALREADY_INACTIVE);
    }
    active = false;
  }

  public void activate() {
    if (active) {
      throw new BusinessException(BookErrorCode.BOOK_ALREADY_ACTIVE);
    }
    active = true;
  }

  private static void replace(Set<UUID> current, Set<UUID> next) {
    current.retainAll(next);
    current.addAll(next);
  }
}
