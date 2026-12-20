package com.codewalnut.catalog.service;

import com.codewalnut.catalog.dto.SearchResponse;
import com.codewalnut.catalog.entity.Category;
import com.codewalnut.catalog.repository.ProductMongoAdapter;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CatalogService {

  private final ProductMongoAdapter products;

  public SearchResponse search(String q, String category, int page, int size) {
    return searchByVisibility(q, category, page, size, true);
  }

  public SearchResponse searchHidden(
    String q,
    String category,
    int page,
    int size
  ) {
    return searchByVisibility(q, category, page, size, false);
  }

  private SearchResponse searchByVisibility(
    String q,
    String category,
    int page,
    int size,
    boolean active
  ) {
    String trimmed = q.trim();
    String prefix = trimmed.toLowerCase(Locale.ROOT);
    if (
      trimmed.length() > 80 || page < 0 || page > 1000 || size < 1 || size > 100
    ) {
      throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Invalid search parameters"
      );
    }
    Category selected = null;
    if (!category.trim().isEmpty()) {
      try {
        selected = Category.valueOf(category.trim());
      } catch (IllegalArgumentException error) {
        throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Invalid category"
        );
      }
    }
    return products.search(prefix, selected, page, size, active);
  }

  public void setVisibility(String id, boolean active) {
    if (!products.setVisibility(id, active)) throw new ResponseStatusException(
      HttpStatus.NOT_FOUND,
      "Product not found"
    );
  }
}
