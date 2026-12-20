package com.codewalnut.catalog;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.codewalnut.catalog.entity.Category;
import com.codewalnut.catalog.repository.ProductMongoAdapter;
import com.codewalnut.catalog.service.CatalogService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class CatalogServiceTest {

  private final ProductMongoAdapter adapter = mock(ProductMongoAdapter.class);
  private final CatalogService service = new CatalogService(adapter);

  @Test
  void normalizesAndPassesValidatedFilters() {
    service.search(" ALPHA ", " TOOLS ", 1, 2);
    verify(adapter).search("alpha", Category.TOOLS, 1, 2, true);
  }

  @Test
  void hiddenSearchUsesTheSameFiltersForInactiveProducts() {
    service.searchHidden(" ALPHA ", " TOOLS ", 0, 20);
    verify(adapter).search("alpha", Category.TOOLS, 0, 20, false);
  }

  @Test
  void rejectsInvalidParameters() {
    assertThrows(ResponseStatusException.class, () ->
      service.search("", "TO", 0, 20)
    );
    assertThrows(ResponseStatusException.class, () ->
      service.search("", "", -1, 20)
    );
    assertThrows(ResponseStatusException.class, () ->
      service.search("", "", 1001, 20)
    );
    assertThrows(ResponseStatusException.class, () ->
      service.search("", "", 0, 101)
    );
    assertThrows(ResponseStatusException.class, () ->
      service.search("x".repeat(81), "", 0, 20)
    );
  }

  @Test
  void missingProductIsNotFound() {
    assertEquals(
      404,
      assertThrows(ResponseStatusException.class, () ->
        service.setVisibility("missing", false)
      )
        .getStatusCode()
        .value()
    );
  }
}
