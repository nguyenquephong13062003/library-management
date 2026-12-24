package com.library.inventory.feature.bookcopy.client;

import com.library.inventory.common.config.RemoteServiceFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class CatalogClientConfig {

  @Bean
  CatalogApi catalogApi(
      RemoteServiceFactory factory, @Value("${library.services.catalog-url}") String baseUrl) {
    return factory.create(CatalogApi.class, baseUrl);
  }
}
