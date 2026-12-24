package com.library.fine.feature.fine.repository;

import com.library.fine.feature.fine.entity.Fine;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FineRepository extends JpaRepository<Fine, UUID>, JpaSpecificationExecutor<Fine> {

  Optional<Fine> findByIdAndMemberUserId(UUID id, UUID memberUserId);

  static Specification<Fine> ownedBy(UUID userId) {
    return (root, query, builder) -> builder.equal(root.get("memberUserId"), userId);
  }

  static Specification<Fine> ofMember(UUID memberId) {
    return (root, query, builder) -> builder.equal(root.get("memberId"), memberId);
  }

  static Specification<Fine> ofLoan(UUID loanId) {
    return (root, query, builder) -> builder.equal(root.get("loanId"), loanId);
  }
}
