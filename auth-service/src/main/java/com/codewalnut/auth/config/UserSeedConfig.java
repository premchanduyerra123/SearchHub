package com.codewalnut.auth.config;

import com.codewalnut.auth.entity.User;
import com.codewalnut.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class UserSeedConfig {

  @Bean
  ApplicationRunner seedUsers(
    UserRepository users,
    BCryptPasswordEncoder encoder,
    @Value("${app.viewer-password}") String viewer,
    @Value("${app.admin-password}") String admin
  ) {
    return args -> {
      if (!viewer.isBlank() && !users.existsById("viewer")) {
        users.save(new User("viewer", encoder.encode(viewer), "VIEWER"));
      }
      if (!admin.isBlank() && !users.existsById("admin")) {
        users.save(new User("admin", encoder.encode(admin), "ADMIN"));
      }
    };
  }
}
