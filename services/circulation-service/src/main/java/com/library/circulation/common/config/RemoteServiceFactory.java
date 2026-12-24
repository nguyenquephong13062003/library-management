package com.library.circulation.common.config;

import org.slf4j.MDC;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.endpoint.RestClientClientCredentialsTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.security.oauth2.core.http.converter.OAuth2AccessTokenResponseHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/** Creates clients for other services: own service token, timeouts and correlation ID included. */
@Component
public class RemoteServiceFactory {

  private static final String REGISTRATION_ID = "library-internal";

  // One shared principal, so that the token is cached per service and not per library user.
  private static final Authentication SERVICE_PRINCIPAL =
      new AnonymousAuthenticationToken(
          REGISTRATION_ID, REGISTRATION_ID, AuthorityUtils.createAuthorityList("ROLE_SERVICE"));

  private final RestClient.Builder restClientBuilder;
  private final OAuth2ClientHttpRequestInterceptor tokenInterceptor;

  public RemoteServiceFactory(
      RestClient.Builder restClientBuilder,
      HttpClientSettings httpClientSettings,
      ClientRegistrationRepository registrations,
      OAuth2AuthorizedClientService authorizedClients) {
    this.restClientBuilder = restClientBuilder;
    this.tokenInterceptor = tokenInterceptor(registrations, authorizedClients, httpClientSettings);
  }

  public <T> T create(Class<T> api, String baseUrl) {
    RestClient restClient =
        restClientBuilder
            .clone()
            .baseUrl(baseUrl)
            .requestInterceptor(tokenInterceptor)
            .requestInterceptor((request, body, execution) -> {
              String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
              if (correlationId != null) {
                request.getHeaders().set(CorrelationIdFilter.HEADER, correlationId);
              }
              return execution.execute(request, body);
            })
            .build();
    return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
        .build()
        .createClient(api);
  }

  private static OAuth2ClientHttpRequestInterceptor tokenInterceptor(
      ClientRegistrationRepository registrations,
      OAuth2AuthorizedClientService authorizedClients,
      HttpClientSettings settings) {
    // The default token client has no timeout, so a hanging Keycloak would block every call.
    ClientHttpRequestFactory requestFactory =
        ClientHttpRequestFactoryBuilder.detect().build(settings);
    var tokenClient = new RestClientClientCredentialsTokenResponseClient();
    tokenClient.setRestClient(
        RestClient.builder()
            .requestFactory(requestFactory)
            .configureMessageConverters(converters ->
                converters
                    .addCustomConverter(new FormHttpMessageConverter())
                    .addCustomConverter(new OAuth2AccessTokenResponseHttpMessageConverter()))
            .build());
    var manager =
        new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrations, authorizedClients);
    manager.setAuthorizedClientProvider(
        OAuth2AuthorizedClientProviderBuilder.builder()
            .clientCredentials(builder -> builder.accessTokenResponseClient(tokenClient))
            .build());
    var interceptor = new OAuth2ClientHttpRequestInterceptor(manager);
    interceptor.setClientRegistrationIdResolver(request -> REGISTRATION_ID);
    interceptor.setPrincipalResolver(request -> SERVICE_PRINCIPAL);
    // Drops the cached token after a 401, for example when Keycloak has rotated its keys.
    interceptor.setAuthorizationFailureHandler(
        OAuth2ClientHttpRequestInterceptor.authorizationFailureHandler(authorizedClients));
    return interceptor;
  }
}
