package com.library.catalog.feature.author.service;

import com.library.catalog.common.exception.BusinessException;
import com.library.catalog.common.persistence.LikePattern;
import com.library.catalog.common.persistence.PageQuery;
import com.library.catalog.common.security.AnyRole;
import com.library.catalog.common.security.StaffOnly;
import com.library.catalog.feature.author.dto.AuthorResponse;
import com.library.catalog.feature.author.dto.CreateAuthorRequest;
import com.library.catalog.feature.author.dto.UpdateAuthorRequest;
import com.library.catalog.feature.author.entity.Author;
import com.library.catalog.feature.author.exception.AuthorErrorCode;
import com.library.catalog.feature.author.mapper.AuthorMapper;
import com.library.catalog.feature.author.repository.AuthorRepository;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorService {

  private static final Set<String> SORTABLE = Set.of("fullName", "createdAt");

  private final AuthorRepository authorRepository;
  private final AuthorMapper authorMapper;

  @AnyRole
  public Page<AuthorResponse> search(String q, PageQuery page) {
    return authorRepository
        .search(LikePattern.contains(q), page.toPageable(SORTABLE, Sort.by("fullName")))
        .map(authorMapper::toResponse);
  }

  @AnyRole
  public AuthorResponse getById(UUID id) {
    return authorMapper.toResponse(find(id));
  }

  /** Unknown IDs are simply missing from the result. */
  @AnyRole
  public List<AuthorResponse> getAllById(Collection<UUID> ids) {
    return authorRepository.findAllById(ids).stream().map(authorMapper::toResponse).toList();
  }

  @AnyRole
  public Set<UUID> findIdsByName(String name) {
    return authorRepository.findIdsByName(LikePattern.contains(name));
  }

  @StaffOnly
  @Transactional
  public AuthorResponse create(CreateAuthorRequest request) {
    return authorMapper.toResponse(authorRepository.save(Author.create(request.fullName())));
  }

  @StaffOnly
  @Transactional
  public AuthorResponse update(UUID id, UpdateAuthorRequest request) {
    Author author = find(id);
    author.requireVersion(request.version());
    author.rename(request.fullName());
    return authorMapper.toResponse(authorRepository.saveAndFlush(author));
  }

  @StaffOnly
  @Transactional
  public void delete(UUID id) {
    Author author = find(id);
    try {
      authorRepository.delete(author);
      // The books_authors foreign key decides, so a book added at the same moment is not missed.
      authorRepository.flush();
    } catch (DataIntegrityViolationException ex) {
      throw new BusinessException(AuthorErrorCode.AUTHOR_IN_USE);
    }
  }

  private Author find(UUID id) {
    return authorRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(AuthorErrorCode.AUTHOR_NOT_FOUND));
  }
}
