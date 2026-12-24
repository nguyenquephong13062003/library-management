package com.library.catalog.feature.author.mapper;

import com.library.catalog.feature.author.dto.AuthorResponse;
import com.library.catalog.feature.author.entity.Author;
import org.mapstruct.Mapper;

@Mapper
public interface AuthorMapper {

  AuthorResponse toResponse(Author author);
}
