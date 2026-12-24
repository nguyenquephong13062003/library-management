package com.library.member.feature.member.service;

import com.library.member.common.exception.BusinessException;
import com.library.member.common.persistence.LikePattern;
import com.library.member.common.persistence.PageQuery;
import com.library.member.common.security.AnyRole;
import com.library.member.common.security.CurrentUser;
import com.library.member.common.security.MemberOnly;
import com.library.member.common.security.Role;
import com.library.member.common.security.StaffOnly;
import com.library.member.feature.member.dto.CreateMemberRequest;
import com.library.member.feature.member.dto.MemberResponse;
import com.library.member.feature.member.dto.MemberSearchRequest;
import com.library.member.feature.member.dto.MemberSummaryResponse;
import com.library.member.feature.member.dto.UpdateMemberRequest;
import com.library.member.feature.member.entity.CardStatus;
import com.library.member.feature.member.entity.Member;
import com.library.member.feature.member.exception.MemberErrorCode;
import com.library.member.feature.member.mapper.MemberMapper;
import com.library.member.feature.member.repository.MemberRepository;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

  private static final Set<String> SORTABLE = Set.of("fullName", "cardNumber", "createdAt");

  private final MemberRepository memberRepository;
  private final MemberMapper memberMapper;
  private final CurrentUser currentUser;

  @StaffOnly
  public Page<MemberSummaryResponse> search(MemberSearchRequest request, PageQuery page) {
    Set<CardStatus> statuses =
        request.cardStatus() == null || request.cardStatus().isEmpty()
            ? EnumSet.allOf(CardStatus.class)
            : request.cardStatus();
    return memberRepository
        .search(
            LikePattern.contains(request.q()),
            statuses,
            page.toPageable(SORTABLE, Sort.by("fullName")))
        .map(memberMapper::toSummary);
  }

  @MemberOnly
  public MemberResponse getMine() {
    return required(memberRepository.findByUserId(currentUser.id()));
  }

  /** Readers see only their own record; anything else looks as if it did not exist. */
  @AnyRole
  public MemberResponse getById(UUID id) {
    boolean seesAll = currentUser.hasAnyRole(Role.ADMIN, Role.LIBRARIAN, Role.SERVICE);
    return required(
        seesAll
            ? memberRepository.findById(id)
            : memberRepository.findByIdAndUserId(id, currentUser.id()));
  }

  @StaffOnly
  @Transactional
  public MemberResponse create(CreateMemberRequest request) {
    String email = normalize(request.email());
    rejectIf(
        memberRepository.existsByCardNumber(request.cardNumber()),
        MemberErrorCode.MEMBER_CARD_NUMBER_EXISTS);
    rejectIf(memberRepository.existsByEmail(email), MemberErrorCode.MEMBER_EMAIL_EXISTS);
    rejectIf(memberRepository.existsByUserId(request.userId()), MemberErrorCode.MEMBER_USER_EXISTS);
    Member member =
        Member.create(
            request.userId(),
            request.cardNumber(),
            request.fullName(),
            email,
            request.phone(),
            request.cardExpiresOn());
    return memberMapper.toResponse(memberRepository.save(member));
  }

  @StaffOnly
  @Transactional
  public MemberResponse update(UUID id, UpdateMemberRequest request) {
    String email = normalize(request.email());
    return change(
        id,
        member -> {
          member.requireVersion(request.version());
          rejectIf(
              memberRepository.existsByEmailAndIdNot(email, id),
              MemberErrorCode.MEMBER_EMAIL_EXISTS);
          member.update(request.fullName(), email, request.phone(), request.cardExpiresOn());
        });
  }

  @StaffOnly
  @Transactional
  public MemberResponse suspendCard(UUID id) {
    return change(id, Member::suspendCard);
  }

  @StaffOnly
  @Transactional
  public MemberResponse reactivateCard(UUID id) {
    return change(id, Member::reactivateCard);
  }

  @StaffOnly
  @Transactional
  public MemberResponse closeCard(UUID id) {
    return change(id, Member::closeCard);
  }

  private MemberResponse change(UUID id, Consumer<Member> change) {
    Member member =
        memberRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
    change.accept(member);
    return memberMapper.toResponse(memberRepository.saveAndFlush(member));
  }

  private MemberResponse required(Optional<Member> member) {
    return member
        .map(memberMapper::toResponse)
        .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
  }

  private static String normalize(String email) {
    return email.toLowerCase(Locale.ROOT);
  }

  private static void rejectIf(boolean invalid, MemberErrorCode errorCode) {
    if (invalid) {
      throw new BusinessException(errorCode);
    }
  }
}
