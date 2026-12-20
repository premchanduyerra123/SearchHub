package com.codewalnut.catalog.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  @Bean
  JwtDecoder jwtDecoder(@Value("${app.jwt-secret}") String secret) {
    byte[] key = secret.getBytes(StandardCharsets.UTF_8);
    if (key.length < 32) throw new IllegalArgumentException(
      "JWT_SECRET must contain at least 32 UTF-8 bytes"
    );
    NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(
      new SecretKeySpec(key, "HmacSHA256")
    )
      .macAlgorithm(MacAlgorithm.HS256)
      .build();
    decoder.setJwtValidator(
      new DelegatingOAuth2TokenValidator<>(
        new JwtTimestampValidator(Duration.ZERO),
        new JwtIssuerValidator("codewalnut-catalog"),
        jwt ->
          jwt.getExpiresAt() == null
            ? OAuth2TokenValidatorResult.failure(
                new OAuth2Error("invalid_token", "Expiry required", null)
              )
            : OAuth2TokenValidatorResult.success()
      )
    );
    return decoder;
  }

  @Bean
  SecurityFilterChain security(HttpSecurity http) throws Exception {
    JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
    roles.setAuthoritiesClaimName("roles");
    roles.setAuthorityPrefix("ROLE_");
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(roles);
    return http
      .csrf(csrf -> csrf.disable())
      .sessionManagement(session ->
        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
      )
      .authorizeHttpRequests(auth ->
        auth
          .requestMatchers(HttpMethod.GET, "/api/products/search")
          .hasAnyRole("VIEWER", "ADMIN")
          .requestMatchers(HttpMethod.GET, "/api/products/hidden")
          .hasRole("ADMIN")
          .requestMatchers(HttpMethod.PATCH, "/api/products/*/visibility")
          .hasRole("ADMIN")
          .anyRequest()
          .denyAll()
      )
      .oauth2ResourceServer(resource ->
        resource.jwt(jwt -> jwt.jwtAuthenticationConverter(converter))
      )
      .build();
  }
}
