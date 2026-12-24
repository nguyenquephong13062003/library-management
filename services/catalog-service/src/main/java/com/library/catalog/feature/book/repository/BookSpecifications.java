package com.library.catalog.feature.book.repository;

import com.library.catalog.common.persistence.LikePattern;
import com.library.catalog.feature.book.entity.Book;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import java.util.Collection;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

/** Optional search filters; each one is added only when the caller uses it. */
public final class BookSpecifications {

  private BookSpecifications() {}

  /** Matches the title without case or accents, the exact ISBN, or one of the given authors. */
  public static Specification<Book> matches(String text, Collection<UUID> matchingAuthorIds) {
    return (root, query, builder) -> {
      Predicate title =
          builder.like(
              normalized(builder, root.get("title")),
              normalized(builder, builder.literal(LikePattern.contains(text))),
              LikePattern.ESCAPE);
      Predicate isbn = builder.equal(root.get("isbn"), text.strip());
      if (matchingAuthorIds.isEmpty()) {
        return builder.or(title, isbn);
      }
      return builder.or(
          title, isbn, hasAny("authorIds", matchingAuthorIds).toPredicate(root, query, builder));
    };
  }

  public static Specification<Book> hasAuthor(UUID authorId) {
    return (root, query, builder) ->
        builder.isMember(authorId, root.<Collection<UUID>>get("authorIds"));
  }

  public static Specification<Book> hasCategory(UUID categoryId) {
    return (root, query, builder) ->
        builder.isMember(categoryId, root.<Collection<UUID>>get("categoryIds"));
  }

  public static Specification<Book> isActive(boolean active) {
    return (root, query, builder) -> builder.equal(root.get("active"), active);
  }

  // A subquery instead of a join, because a join would repeat a book once per matching author.
  private static Specification<Book> hasAny(String collection, Collection<UUID> ids) {
    return (root, query, builder) -> {
      var subquery = query.subquery(UUID.class);
      var book = subquery.from(Book.class);
      subquery.select(book.get("id")).where(book.join(collection).in(ids));
      return root.get("id").in(subquery);
    };
  }

  private static Expression<String> normalized(CriteriaBuilder builder, Expression<String> text) {
    return builder.function("unaccent", String.class, builder.lower(text));
  }
}
