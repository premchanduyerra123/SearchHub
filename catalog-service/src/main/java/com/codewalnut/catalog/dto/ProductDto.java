package com.codewalnut.catalog.dto;

import com.codewalnut.catalog.entity.Category;
import com.codewalnut.catalog.entity.Product;

public record ProductDto(
  String id,
  String name,
  Category category,
  int priceCents
) {
  public static ProductDto from(Product product) {
    return new ProductDto(
      product.id(),
      product.name(),
      product.category(),
      product.priceCents()
    );
  }
}
