package com.library.catalog.feature.book.mapper;

import com.library.catalog.feature.author.dto.AuthorResponse;
import com.library.catalog.feature.book.dto.BookResponse;
import com.library.catalog.feature.book.dto.BookSummaryResponse;
import com.library.catalog.feature.book.dto.CreateBookRequest;
import com.library.catalog.feature.book.dto.NamedReference;
import com.library.catalog.feature.book.dto.UpdateBookRequest;
import com.library.catalog.feature.book.entity.Book;
import com.library.catalog.feature.book.entity.BookDetails;
import com.library.catalog.feature.category.dto.CategoryResponse;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface BookMapper {

  @Mapping(target = "isActive", source = "book.active")
  BookResponse toResponse(Book book, List<NamedReference> authors, List<NamedReference> categories);

  @Mapping(target = "isActive", source = "book.active")
  BookSummaryResponse toSummary(Book book, List<NamedReference> authors);

  BookDetails toDetails(CreateBookRequest request);

  BookDetails toDetails(UpdateBookRequest request);

  @Mapping(target = "name", source = "fullName")
  NamedReference toReference(AuthorResponse author);

  NamedReference toReference(CategoryResponse category);
}
