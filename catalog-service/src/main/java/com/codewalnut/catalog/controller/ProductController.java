package com.codewalnut.catalog.controller;

import com.codewalnut.catalog.dto.SearchResponse;
import com.codewalnut.catalog.dto.VisibilityRequest;
import com.codewalnut.catalog.service.CatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

  private final CatalogService service;

  @GetMapping("/search")
  public SearchResponse search(
    @RequestParam(defaultValue = "") String q,
    @RequestParam(defaultValue = "") String category,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size
  ) {
    return service.search(q, category, page, size);
  }

  @GetMapping("/hidden")
  public SearchResponse hidden(
    @RequestParam(defaultValue = "") String q,
    @RequestParam(defaultValue = "") String category,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size
  ) {
    return service.searchHidden(q, category, page, size);
  }

  @PatchMapping("/{id}/visibility")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void visibility(
    @PathVariable String id,
    @Valid @RequestBody VisibilityRequest request
  ) {
    service.setVisibility(id, request.active());
  }
}
