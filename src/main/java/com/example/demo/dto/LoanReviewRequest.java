package com.example.demo.dto;

import com.example.demo.enums.Decision;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoanReviewRequest(
  @NotNull Decision decision,
  @Size(max = 500) String notes
) {}