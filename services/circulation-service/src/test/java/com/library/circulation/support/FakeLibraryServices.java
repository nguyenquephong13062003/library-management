package com.library.circulation.support;

import com.library.circulation.common.response.ApiResponse;
import com.library.circulation.feature.loan.client.CatalogApi;
import com.library.circulation.feature.loan.client.InventoryApi;
import com.library.circulation.feature.loan.client.MemberApi;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

/**
 * Stands in for the other services. Every unknown ID behaves normally; tests register only the IDs
 * that must misbehave, so parallel or repeated tests never affect each other.
 */
@TestConfiguration(proxyBeanMethods = false)
public class FakeLibraryServices {

  public static final Set<UUID> UNKNOWN = ConcurrentHashMap.newKeySet();
  public static final Set<UUID> INACTIVE_BOOKS = ConcurrentHashMap.newKeySet();
  public static final Set<UUID> BOOKS_WITHOUT_COPY = ConcurrentHashMap.newKeySet();
  public static final Set<UUID> BOOKS_WITH_BROKEN_INVENTORY = ConcurrentHashMap.newKeySet();
  public static final Map<UUID, MemberApi.Member> MEMBERS = new ConcurrentHashMap<>();
  public static final Map<UUID, InventoryApi.Reservation> RESERVATIONS = new ConcurrentHashMap<>();

  @Bean
  @Primary
  CatalogApi fakeCatalogApi() {
    return id -> {
      requireKnown(id);
      return ApiResponse.of(
          new CatalogApi.Book(id, "Dế Mèn phiêu lưu ký", !INACTIVE_BOOKS.contains(id)));
    };
  }

  @Bean
  @Primary
  MemberApi fakeMemberApi() {
    return id -> {
      requireKnown(id);
      return ApiResponse.of(MEMBERS.computeIfAbsent(id, FakeLibraryServices::activeMember));
    };
  }

  @Bean
  @Primary
  InventoryApi fakeInventoryApi() {
    return request -> {
      if (BOOKS_WITH_BROKEN_INVENTORY.contains(request.bookId())) {
        throw new ResourceAccessException("connection refused");
      }
      if (BOOKS_WITHOUT_COPY.contains(request.bookId())) {
        throw error(HttpStatus.UNPROCESSABLE_CONTENT);
      }
      return ApiResponse.of(
          RESERVATIONS.computeIfAbsent(
              request.loanId(),
              loanId -> new InventoryApi.Reservation(UUID.randomUUID(), "BC-" + loanId)));
    };
  }

  public static MemberApi.Member activeMember(UUID id) {
    return new MemberApi.Member(id, UUID.randomUUID(), "ACTIVE", LocalDate.of(2099, 1, 1));
  }

  private static void requireKnown(UUID id) {
    if (UNKNOWN.contains(id)) {
      throw error(HttpStatus.NOT_FOUND);
    }
  }

  private static HttpClientErrorException error(HttpStatus status) {
    return HttpClientErrorException.create(
        status, status.getReasonPhrase(), HttpHeaders.EMPTY, new byte[0], StandardCharsets.UTF_8);
  }
}
