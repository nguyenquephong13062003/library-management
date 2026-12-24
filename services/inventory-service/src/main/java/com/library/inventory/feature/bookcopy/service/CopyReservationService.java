package com.library.inventory.feature.bookcopy.service;

import com.library.inventory.common.exception.BusinessException;
import com.library.inventory.common.persistence.ProcessedMessages;
import com.library.inventory.common.security.ServiceOnly;
import com.library.inventory.feature.bookcopy.dto.CopyReservationResponse;
import com.library.inventory.feature.bookcopy.dto.CreateCopyReservationRequest;
import com.library.inventory.feature.bookcopy.entity.BookCopy;
import com.library.inventory.feature.bookcopy.entity.CopyReservation;
import com.library.inventory.feature.bookcopy.exception.BookCopyErrorCode;
import com.library.inventory.feature.bookcopy.mapper.BookCopyMapper;
import com.library.inventory.feature.bookcopy.repository.BookCopyRepository;
import com.library.inventory.feature.bookcopy.repository.CopyReservationRepository;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CopyReservationService {

  private final CopyReservationRepository reservationRepository;
  private final BookCopyRepository bookCopyRepository;
  private final BookCopyMapper bookCopyMapper;
  private final ProcessedMessages processedMessages;
  private final Clock clock;

  /** Safe to repeat: the same loan always gets the same copy. */
  @ServiceOnly
  @Transactional
  public CopyReservationResponse reserve(CreateCopyReservationRequest request) {
    Optional<CopyReservation> existing = reservationRepository.findByLoanId(request.loanId());
    if (existing.isPresent()) {
      if (!existing.get().isHeld()) {
        throw new BusinessException(BookCopyErrorCode.COPY_RESERVATION_RELEASED);
      }
      return bookCopyMapper.toResponse(existing.get());
    }
    BookCopy copy =
        bookCopyRepository
            .lockFreeCopy(request.bookId())
            .or(() -> bookCopyRepository.waitForFreeCopy(request.bookId()))
            .orElseThrow(() -> new BusinessException(BookCopyErrorCode.NO_COPY_AVAILABLE));
    CopyReservation reservation =
        reservationRepository.save(CopyReservation.hold(request.loanId(), copy));
    log.info("Copy {} reserved for loan {}", copy.getId(), request.loanId());
    return bookCopyMapper.toResponse(reservation);
  }

  /** Called only by the message consumer, so there is no user whose role could be checked. */
  @Transactional
  public void releaseReturnedCopy(UUID messageId, UUID loanId) {
    if (!processedMessages.markIfNew(messageId)) {
      log.info("Message {} was already handled", messageId);
      return;
    }
    CopyReservation reservation =
        reservationRepository
            .findByLoanId(loanId)
            .orElseThrow(() -> new IllegalStateException("No reservation for loan " + loanId));
    if (reservation.isHeld()) {
      reservation.release(clock.instant());
      log.info("Copy {} is available again", reservation.getBookCopy().getId());
    }
  }
}
