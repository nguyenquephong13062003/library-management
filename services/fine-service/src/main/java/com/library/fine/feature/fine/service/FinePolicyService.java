package com.library.fine.feature.fine.service;

import com.library.fine.common.config.LibraryCalendar;
import com.library.fine.common.exception.BusinessException;
import com.library.fine.common.persistence.PageQuery;
import com.library.fine.common.security.AdminOnly;
import com.library.fine.common.security.StaffOnly;
import com.library.fine.feature.fine.dto.CreateFinePolicyRequest;
import com.library.fine.feature.fine.dto.FinePolicyResponse;
import com.library.fine.feature.fine.entity.FinePolicy;
import com.library.fine.feature.fine.exception.FineErrorCode;
import com.library.fine.feature.fine.mapper.FineMapper;
import com.library.fine.feature.fine.repository.FinePolicyRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinePolicyService {

  private static final Set<String> SORTABLE = Set.of("validFrom");

  private final FinePolicyRepository finePolicyRepository;
  private final FineMapper fineMapper;
  private final LibraryCalendar calendar;

  @StaffOnly
  public Page<FinePolicyResponse> list(PageQuery page) {
    return finePolicyRepository
        .findAll(page.toPageable(SORTABLE, Sort.by("validFrom").descending()))
        .map(fineMapper::toResponse);
  }

  /** Starts tomorrow at the earliest, because today's returns may already have been charged. */
  @AdminOnly
  @Transactional
  public FinePolicyResponse create(CreateFinePolicyRequest request) {
    if (!request.validFrom().isAfter(calendar.today())) {
      throw new BusinessException(FineErrorCode.FINE_POLICY_START_IN_PAST);
    }
    if (finePolicyRepository.existsByValidFromGreaterThanEqual(request.validFrom())) {
      throw new BusinessException(FineErrorCode.FINE_POLICY_PERIOD_CONFLICT);
    }
    finePolicyRepository
        .findByValidToIsNull()
        .ifPresent(current -> {
          current.endOn(request.validFrom());
          // Written first: the database refuses overlapping periods at every statement.
          finePolicyRepository.saveAndFlush(current);
        });
    return fineMapper.toResponse(
        finePolicyRepository.save(FinePolicy.startingOn(request.validFrom(), request.dailyRate())));
  }
}
