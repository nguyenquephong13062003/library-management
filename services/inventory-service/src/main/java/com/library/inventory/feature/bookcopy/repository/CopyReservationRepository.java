package com.library.inventory.feature.bookcopy.repository;

import com.library.inventory.feature.bookcopy.entity.CopyReservation;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CopyReservationRepository extends JpaRepository<CopyReservation, UUID> {

  @EntityGraph(attributePaths = "bookCopy")
  Optional<CopyReservation> findByLoanId(UUID loanId);
}
