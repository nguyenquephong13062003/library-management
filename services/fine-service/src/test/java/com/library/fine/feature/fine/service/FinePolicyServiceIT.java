package com.library.fine.feature.fine.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.fine.common.config.LibraryCalendar;
import com.library.fine.common.security.Role;
import com.library.fine.feature.fine.repository.FinePolicyRepository;
import com.library.fine.support.ApiClient;
import com.library.fine.support.IntegrationTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Rolled back after each test, because the rate applies to the whole library. */
@IntegrationTest
@Transactional
class FinePolicyServiceIT {

  private static final String POLICIES = "/api/v1/fine-policies";

  @Autowired private ApiClient api;
  @Autowired private LibraryCalendar calendar;
  @Autowired private FinePolicyRepository finePolicyRepository;

  @Test
  void create_newRate_endsTheOldRateOnThatDay() throws Exception {
    // The contract test may already have planned a rate for 2035.
    finePolicyRepository.findAll().stream()
        .filter(policy -> policy.getValidFrom().isAfter(calendar.today()))
        .forEach(finePolicyRepository::delete);
    finePolicyRepository.flush();
    finePolicyRepository.findInForceOn(calendar.today()).orElseThrow().endOn(null);
    LocalDate start = calendar.today().plusDays(1);

    create(8000, start).andExpect(status().isCreated());

    assertThat(rateOn(start.minusDays(1))).isEqualByComparingTo("5000");
    assertThat(rateOn(start)).isEqualByComparingTo("8000");
    create(9000, start)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("FINE_POLICY_PERIOD_CONFLICT"));
  }

  @Test
  void create_startingToday_returnsUnprocessable() throws Exception {
    create(8000, calendar.today())
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("FINE_POLICY_START_IN_PAST"));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, -1, 10_000_001})
  void create_rateOutOfRange_returnsBadRequest(int rate) throws Exception {
    create(rate, calendar.today().plusDays(1))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("dailyRate"));
  }

  @Test
  void list_byStaff_containsTheFirstRate() throws Exception {
    api.get(Role.LIBRARIAN, POLICIES + "?sort=validFrom,asc")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].validFrom").value("2026-01-01"));
  }

  private ResultActions create(int rate, LocalDate validFrom) throws Exception {
    return api.post(
        Role.ADMIN, Map.of("dailyRate", rate, "validFrom", validFrom.toString()), POLICIES);
  }

  private BigDecimal rateOn(LocalDate day) {
    return finePolicyRepository.findInForceOn(day).orElseThrow().getDailyRate();
  }
}
