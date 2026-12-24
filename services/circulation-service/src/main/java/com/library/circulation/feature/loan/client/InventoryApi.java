package com.library.circulation.feature.loan.client;

import com.library.circulation.common.response.ApiResponse;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;

/** The part of the inventory-service contract used here. */
public interface InventoryApi {

  @PostExchange("/api/v1/copy-reservations")
  ApiResponse<Reservation> reserve(@RequestBody ReservationRequest request);

  record ReservationRequest(UUID loanId, UUID bookId) {}

  record Reservation(UUID bookCopyId, String barcode) {}
}
