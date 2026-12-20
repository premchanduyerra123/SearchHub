package com.codewalnut.auth.controller;

import com.codewalnut.auth.dto.LoginRequest;
import com.codewalnut.auth.dto.LoginResponse;
import com.codewalnut.auth.service.LoginService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

  private final LoginService service;

  @PostMapping("/api/auth/login")
  public LoginResponse login(@Valid @RequestBody LoginRequest request) {
    return service.login(request);
  }
}
