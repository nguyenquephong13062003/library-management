package com.library.circulation.feature.loan.client;

import com.library.circulation.common.config.RemoteServiceFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class LibraryServicesClientConfig {

  @Bean
  CatalogApi catalogApi(
      RemoteServiceFactory factory, @Value("${library.services.catalog-url}") String baseUrl) {
    return factory.create(CatalogApi.class, baseUrl);
  }

  @Bean
  MemberApi memberApi(
      RemoteServiceFactory factory, @Value("${library.services.member-url}") String baseUrl) {
    return factory.create(MemberApi.class, baseUrl);
  }

  @Bean
  InventoryApi inventoryApi(
      RemoteServiceFactory factory, @Value("${library.services.inventory-url}") String baseUrl) {
    return factory.create(InventoryApi.class, baseUrl);
  }
}
