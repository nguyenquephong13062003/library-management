package com.library.inventory.feature.bookcopy.client;

import com.library.inventory.common.config.RemoteCaller;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Component
@RequiredArgsConstructor
public class CatalogClient {

  private final CatalogApi catalogApi;
  private final RemoteCaller remoteCaller;

  public boolean bookExists(UUID bookId) {
    try {
      remoteCaller.call("catalog-service", () -> catalogApi.getBook(bookId));
      return true;
    } catch (HttpClientErrorException.NotFound ex) {
      return false;
    }
  }
}
