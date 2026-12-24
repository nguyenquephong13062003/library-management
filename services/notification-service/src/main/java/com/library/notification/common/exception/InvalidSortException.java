package com.library.notification.common.exception;

import java.util.Set;
import java.util.TreeSet;

public class InvalidSortException extends RuntimeException {

  public InvalidSortException(Set<String> sortableFields) {
    super(
        "must be one of "
            + new TreeSet<>(sortableFields)
            + ", optionally followed by ,asc or ,desc");
  }
}
