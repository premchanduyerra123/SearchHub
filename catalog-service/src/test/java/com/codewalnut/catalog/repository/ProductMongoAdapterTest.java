package com.codewalnut.catalog.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ProductMongoAdapterTest {

  @Test
  void escapesRegexMetacharacters() {
    assertEquals("a\\+b", ProductMongoAdapter.literalPrefix("a+b"));
    assertEquals("\\.\\*", ProductMongoAdapter.literalPrefix(".*"));
  }
}
