package com.library.fine.feature.fine.repository;

import com.library.fine.feature.fine.entity.FinePolicy;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FinePolicyRepository extends JpaRepository<FinePolicy, UUID> {

  boolean existsByValidFromGreaterThanEqual(LocalDate day);

  Optional<FinePolicy> findByValidToIsNull();

  @Query(
      """
      select p from FinePolicy p
      where p.validFrom <= :day and (p.validTo is null or p.validTo > :day)
      """)
  Optional<FinePolicy> findInForceOn(LocalDate day);
}
