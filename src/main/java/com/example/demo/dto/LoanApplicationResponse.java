package com.example.demo.dto;

import com.example.demo.enums.LoanStatus;
import java.time.LocalDateTime;

public record LoanApplicationResponse(
  Long id,
  double amount,
  double monthlyIncome,
  int employmentMonths,
  String purpose,
  int riskScore,
  LoanStatus status,
  LocalDateTime createdAt
) {}