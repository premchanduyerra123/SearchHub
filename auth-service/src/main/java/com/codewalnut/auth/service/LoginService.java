package com.codewalnut.auth.service;

import com.codewalnut.auth.dto.LoginRequest;
import com.codewalnut.auth.dto.LoginResponse;
import com.codewalnut.auth.entity.User;
import com.codewalnut.auth.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LoginService {

  private final UserRepository users;
  private final BCryptPasswordEncoder passwords;
  private final JwtEncoder tokens;

  public LoginResponse login(LoginRequest request) {
    User user = users.findById(request.username()).orElse(null);
    if (
      user == null ||
      !passwords.matches(request.password(), user.passwordHash())
    ) {
      throw new ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Invalid username or password"
      );
    }
    Instant now = Instant.now();
    JwtClaimsSet claims = JwtClaimsSet.builder()
      .issuer("codewalnut-catalog")
      .subject(user.username())
      .issuedAt(now)
      .expiresAt(now.plusSeconds(1800))
      .claim("roles", List.of(user.role()))
      .build();
    String token = tokens
      .encode(
        JwtEncoderParameters.from(
          JwsHeader.with(MacAlgorithm.HS256).build(),
          claims
        )
      )
      .getTokenValue();
    return new LoginResponse(token, user.role());
  }
}
