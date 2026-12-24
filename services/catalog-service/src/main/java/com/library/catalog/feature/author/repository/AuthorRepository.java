package com.library.catalog.feature.author.repository;

import com.library.catalog.feature.author.entity.Author;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AuthorRepository extends JpaRepository<Author, UUID> {

  /** Ignores case and Vietnamese accents. The pattern must already have its wildcards escaped. */
  @Query(
      """
      select a from Author a
      where cast(function('unaccent', lower(a.fullName)) as String)
          like cast(function('unaccent', lower(:pattern)) as String) escape '!'
      """)
  Page<Author> search(String pattern, Pageable pageable);

  @Query(
      """
      select a.id from Author a
      where cast(function('unaccent', lower(a.fullName)) as String)
          like cast(function('unaccent', lower(:pattern)) as String) escape '!'
      """)
  Set<UUID> findIdsByName(String pattern);
}
