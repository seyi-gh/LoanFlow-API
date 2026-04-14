package com.example.demo.dto;

import com.example.demo.enums.Role;
import java.time.LocalDateTime;

public record UserResponse(
  Long id,
  String email,
  Role role,
  LocalDateTime createdAt
) {}