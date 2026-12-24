package com.library.notification.common.security;

import java.util.Arrays;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** The caller of the current request, taken from the verified token. */
@Component
public class CurrentUser {

  /** The Keycloak user ID (the token subject). */
  public UUID id() {
    return UUID.fromString(authentication().getName());
  }

  public boolean hasAnyRole(Role... roles) {
    return authentication().getAuthorities().stream()
        .anyMatch(authority ->
            Arrays.stream(roles)
                .anyMatch(role -> authority.getAuthority().equals("ROLE_" + role.name())));
  }

  private static Authentication authentication() {
    return SecurityContextHolder.getContext().getAuthentication();
  }
}
