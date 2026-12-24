package com.library.notification.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class KeycloakRolesConverterTest {

  private final KeycloakRolesConverter converter = new KeycloakRolesConverter();

  @Test
  void convert_withRealmRoles_keepsOnlyKnownRoles() {
    Jwt jwt = token(Map.of("roles", List.of("ADMIN", "offline_access")));

    assertThat(converter.convert(jwt))
        .extracting(GrantedAuthority::getAuthority)
        .containsExactly("ROLE_ADMIN");
  }

  @Test
  void convert_withoutRoles_returnsNothing() {
    assertThat(converter.convert(token(Map.of()))).isEmpty();
  }

  private static Jwt token(Map<String, Object> realmAccess) {
    return Jwt.withTokenValue("token")
        .header("alg", "none")
        .claim("realm_access", realmAccess)
        .build();
  }
}
