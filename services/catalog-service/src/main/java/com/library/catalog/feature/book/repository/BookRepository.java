package com.library.catalog.feature.book.repository;

import com.library.catalog.feature.book.entity.Book;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BookRepository extends JpaRepository<Book, UUID>, JpaSpecificationExecutor<Book> {

  boolean existsByIsbn(String isbn);

  boolean existsByIsbnAndIdNot(String isbn, UUID id);
}
