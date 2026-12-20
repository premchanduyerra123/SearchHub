package com.codewalnut.catalog.dto;

import java.util.List;

public record SearchResponse(
  List<ProductDto> items,
  int page,
  int size,
  long total,
  long totalPages
) {}
