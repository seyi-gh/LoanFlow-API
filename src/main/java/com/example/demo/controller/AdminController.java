package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

  private final AdminService adminService;

  @GetMapping("/users")
  public ResponseEntity<List<UserResponse>> getAllUsers() {
    return ResponseEntity.ok(adminService.getAllUsers());
  }

  @PatchMapping("/users/{id}/role")
  public ResponseEntity<UserResponse> changeRole(
    @PathVariable Long id,
    Authentication auth,
    @Valid @RequestBody ChangeRoleRequest req
  ) {
    return ResponseEntity.ok(adminService.changeRole(id, req, auth.getName()));
  }

  @GetMapping("/stats")
  public ResponseEntity<StatsResponse> getStats() {
    return ResponseEntity.ok(adminService.getStats());
  }
}