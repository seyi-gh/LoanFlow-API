package com.example.demo.dto;

import com.example.demo.enums.Role;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(
  @NotNull Role role
) {}