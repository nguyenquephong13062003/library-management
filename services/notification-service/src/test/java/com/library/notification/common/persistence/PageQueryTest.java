package com.library.notification.common.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.library.notification.common.exception.InvalidSortException;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.Sort;

class PageQueryTest {

  private static final Set<String> SORTABLE = Set.of("title");
  private static final Sort DEFAULT_SORT = Sort.by("title");

  @Test
  void toPageable_withoutParameters_usesDefaults() {
    var pageable = new PageQuery(null, null, null).toPageable(SORTABLE, DEFAULT_SORT);

    assertThat(pageable.getPageNumber()).isZero();
    assertThat(pageable.getPageSize()).isEqualTo(20);
    assertThat(pageable.getSort()).isEqualTo(Sort.by("title", "id"));
  }

  @Test
  void toPageable_withDescendingSort_appliesIt() {
    var pageable = new PageQuery(2, 5, "title,desc").toPageable(SORTABLE, DEFAULT_SORT);

    assertThat(pageable.getSort()).isEqualTo(Sort.by("title").descending().and(Sort.by("id")));
  }

  @ParameterizedTest
  @ValueSource(strings = {"password", "title,sideways", "title,asc,desc"})
  void toPageable_withInvalidSort_isRejected(String sort) {
    var query = new PageQuery(0, 20, sort);

    assertThatThrownBy(() -> query.toPageable(SORTABLE, DEFAULT_SORT))
        .isInstanceOf(InvalidSortException.class);
  }
}
