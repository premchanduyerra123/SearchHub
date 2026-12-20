package com.codewalnut.catalog.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.codewalnut.catalog.config.SecurityConfig;
import com.codewalnut.catalog.service.CatalogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class HiddenProductsSecurityTest {

  @Autowired
  MockMvc mvc;

  @MockitoBean
  CatalogService service;

  @MockitoBean
  JwtDecoder decoder;

  @Test
  void hiddenProductsRequireAnAdmin() throws Exception {
    mvc
      .perform(get("/api/products/hidden"))
      .andExpect(status().isUnauthorized());
    mvc
      .perform(
        get("/api/products/hidden").with(
          jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER"))
        )
      )
      .andExpect(status().isForbidden());
    mvc
      .perform(
        get("/api/products/hidden").with(
          jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
        )
      )
      .andExpect(status().isOk());
  }
}
