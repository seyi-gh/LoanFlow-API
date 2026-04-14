package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class LoanController {

  private final LoanService loanService;

  @PostMapping
  @PreAuthorize("hasRole('APPLICANT')")
  public ResponseEntity<LoanApplicationResponse> create(
    Authentication auth,
    @Valid @RequestBody LoanApplicationRequest req
  ) {
    return ResponseEntity.ok(loanService.create(auth.getName(), req));
  }

  @GetMapping("/my")
  @PreAuthorize("hasRole('APPLICANT')")
  public ResponseEntity<List<LoanApplicationResponse>> getMyLoans(Authentication auth) {
    return ResponseEntity.ok(loanService.getMyLoans(auth.getName()));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('APPLICANT')")
  public ResponseEntity<LoanApplicationResponse> getById(
    @PathVariable Long id,
    Authentication auth
  ) {
    return ResponseEntity.ok(loanService.getById(id, auth.getName()));
  }

  @GetMapping("/pending")
  @PreAuthorize("hasRole('ANALYST')")
  public ResponseEntity<List<LoanApplicationResponse>> getPending() {
    return ResponseEntity.ok(loanService.getPending());
  }

  @GetMapping("/analyst/{id}")
  @PreAuthorize("hasRole('ANALYST')")
  public ResponseEntity<LoanApplicationResponse> getByIdAsAnalyst(@PathVariable Long id) {
    return ResponseEntity.ok(loanService.getByIdAsAnalyst(id));
  }

  @PostMapping("/{id}/review")
  @PreAuthorize("hasRole('ANALYST')")
  public ResponseEntity<LoanApplicationResponse> review(
    @PathVariable Long id,
    Authentication auth,
    @Valid @RequestBody LoanReviewRequest req
  ) {
    return ResponseEntity.ok(loanService.review(id, auth.getName(), req));
  }
}