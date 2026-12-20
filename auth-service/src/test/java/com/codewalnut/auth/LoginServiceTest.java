package com.codewalnut.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.codewalnut.auth.dto.LoginRequest;
import com.codewalnut.auth.entity.User;
import com.codewalnut.auth.repository.UserRepository;
import com.codewalnut.auth.service.LoginService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.web.server.ResponseStatusException;

class LoginServiceTest {

  @Test
  void wrongPasswordAndUnknownUserAreRejected() {
    UserRepository users = mock(UserRepository.class);
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    when(users.findById("viewer")).thenReturn(
      Optional.of(new User("viewer", encoder.encode("correct"), "VIEWER"))
    );
    LoginService service = new LoginService(
      users,
      encoder,
      mock(JwtEncoder.class)
    );
    var wrong = assertThrows(ResponseStatusException.class, () ->
      service.login(new LoginRequest("viewer", "wrong"))
    );
    var unknown = assertThrows(ResponseStatusException.class, () ->
      service.login(new LoginRequest("unknown", "wrong"))
    );
    assertEquals(401, wrong.getStatusCode().value());
    assertEquals(wrong.getReason(), unknown.getReason());
  }
}
