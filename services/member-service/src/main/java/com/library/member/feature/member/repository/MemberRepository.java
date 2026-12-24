package com.library.member.feature.member.repository;

import com.library.member.feature.member.entity.CardStatus;
import com.library.member.feature.member.entity.Member;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MemberRepository extends JpaRepository<Member, UUID> {

  Optional<Member> findByUserId(UUID userId);

  Optional<Member> findByIdAndUserId(UUID id, UUID userId);

  boolean existsByUserId(UUID userId);

  boolean existsByCardNumber(String cardNumber);

  boolean existsByEmail(String email);

  boolean existsByEmailAndIdNot(String email, UUID id);

  /** Matches name, card number or email without case or accents. */
  @Query(
      """
      select m from Member m
      where m.cardStatus in :statuses
        and cast(function('unaccent', lower(concat(m.fullName, ' ', m.cardNumber, ' ', m.email)))
                as String)
            like cast(function('unaccent', lower(:pattern)) as String) escape '!'
      """)
  Page<Member> search(String pattern, Collection<CardStatus> statuses, Pageable pageable);
}
