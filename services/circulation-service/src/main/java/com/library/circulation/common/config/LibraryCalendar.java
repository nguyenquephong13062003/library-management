package com.library.circulation.common.config;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Calendar days as people at the library see them; timestamps themselves stay in UTC. */
@Component
public class LibraryCalendar {

  private final Clock clock;
  private final ZoneId zone;

  public LibraryCalendar(Clock clock, @Value("${library.time-zone}") ZoneId zone) {
    this.clock = clock;
    this.zone = zone;
  }

  public Instant now() {
    return clock.instant();
  }

  public LocalDate today() {
    return toDate(now());
  }

  public LocalDate toDate(Instant instant) {
    return instant.atZone(zone).toLocalDate();
  }
}
