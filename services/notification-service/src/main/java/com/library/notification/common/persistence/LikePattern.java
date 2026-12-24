package com.library.notification.common.persistence;

/** Turns user input into a "contains" pattern for LIKE ... ESCAPE '!'. */
public final class LikePattern {

  public static final char ESCAPE = '!';

  private LikePattern() {}

  public static String contains(String text) {
    String value = text == null ? "" : text.strip();
    return "%" + value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
  }
}
