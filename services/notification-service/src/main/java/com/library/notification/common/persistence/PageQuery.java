package com.library.notification.common.persistence;

import com.library.notification.common.exception.InvalidSortException;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Paging parameters shared by every list endpoint. */
public record PageQuery(
    @Min(0) Integer page, @Min(1) @Max(MAX_SIZE) Integer size, @Size(max = 50) String sort) {

  private static final int DEFAULT_SIZE = 20;
  private static final int MAX_SIZE = 100;

  /** Builds a page request; the ID is always added so that pages never overlap. */
  public Pageable toPageable(Set<String> sortableFields, Sort defaultSort) {
    return PageRequest.of(
        page == null ? 0 : page,
        size == null ? DEFAULT_SIZE : size,
        parseSort(sortableFields, defaultSort).and(Sort.by("id")));
  }

  private Sort parseSort(Set<String> sortableFields, Sort defaultSort) {
    if (sort == null || sort.isBlank()) {
      return defaultSort;
    }
    String[] parts = sort.split(",", -1);
    if (parts.length > 2 || !sortableFields.contains(parts[0])) {
      throw new InvalidSortException(sortableFields);
    }
    if (parts.length == 1) {
      return Sort.by(parts[0]);
    }
    return switch (parts[1].toLowerCase(Locale.ROOT)) {
      case "asc" -> Sort.by(parts[0]).ascending();
      case "desc" -> Sort.by(parts[0]).descending();
      default -> throw new InvalidSortException(sortableFields);
    };
  }
}
