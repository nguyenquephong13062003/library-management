package com.library.fine.common.security;

/** Realm roles defined in Keycloak. SERVICE is held only by the services themselves. */
public enum Role {
  ADMIN,
  LIBRARIAN,
  MEMBER,
  SERVICE
}
