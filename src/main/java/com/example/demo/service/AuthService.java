package com.example.demo.service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;

  public AuthResponse register(RegisterRequest req) {
    String normalizedEmail = normalizeEmail(req.email());

    if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Email ya registrado");
    }

    User user = new User();
    user.setEmail(normalizedEmail);
    user.setPassword(passwordEncoder.encode(req.password()));
    userRepository.save(user);

    String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    return new AuthResponse(token, user.getRole().name(),
      System.currentTimeMillis() + jwtUtil.getExpiration());
  }

  public AuthResponse login(LoginRequest req) {
    String normalizedEmail = normalizeEmail(req.email());
    User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas"));

    if (!passwordEncoder.matches(req.password(), user.getPassword())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
    }

    String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    return new AuthResponse(token, user.getRole().name(),
      System.currentTimeMillis() + jwtUtil.getExpiration());
  }

  private String normalizeEmail(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }
}