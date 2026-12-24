package com.library.circulation.feature.loan.client;

import com.library.circulation.common.response.ApiResponse;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

/** The part of the catalog-service contract used here. */
public interface CatalogApi {

  @GetExchange("/api/v1/books/{id}")
  ApiResponse<Book> getBook(@PathVariable UUID id);

  record Book(UUID id, String title, boolean isActive) {}
}
