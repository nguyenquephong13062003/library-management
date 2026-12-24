package com.library.circulation.feature.loan.client;

import com.library.circulation.common.config.RemoteCaller;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

/** Everything that borrowing needs from the other services. */
@Component
@RequiredArgsConstructor
public class LibraryServicesClient {

  private final CatalogApi catalogApi;
  private final MemberApi memberApi;
  private final InventoryApi inventoryApi;
  private final RemoteCaller remoteCaller;

  public Optional<CatalogApi.Book> findBook(UUID id) {
    try {
      return Optional.of(remoteCaller.call("catalog-service", () -> catalogApi.getBook(id)).data());
    } catch (HttpClientErrorException.NotFound ex) {
      return Optional.empty();
    }
  }

  public Optional<MemberApi.Member> findMember(UUID id) {
    try {
      return Optional.of(remoteCaller.call("member-service", () -> memberApi.getMember(id)).data());
    } catch (HttpClientErrorException.NotFound ex) {
      return Optional.empty();
    }
  }

  /**
   * Holds a copy for the loan, or returns empty when none is free. The call may be retried, because
   * inventory-service answers a repeated loan ID with the same copy.
   */
  public Optional<InventoryApi.Reservation> reserveCopy(UUID loanId, UUID bookId) {
    var request = new InventoryApi.ReservationRequest(loanId, bookId);
    try {
      return Optional.of(
          remoteCaller.call("inventory-service", () -> inventoryApi.reserve(request)).data());
    } catch (HttpClientErrorException ex) {
      if (ex.getStatusCode().isSameCodeAs(HttpStatus.UNPROCESSABLE_CONTENT)) {
        return Optional.empty();
      }
      throw ex;
    }
  }
}
