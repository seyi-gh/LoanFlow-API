package com.example.demo.dto;

import jakarta.validation.constraints.*;

public record LoanApplicationRequest(
  @NotNull @Positive @DecimalMax("1000000.00") double amount,
  @NotNull @Positive @DecimalMax("100000.00") double monthlyIncome,
  @NotNull @Min(0) @Max(600) int employmentMonths,
  @NotBlank @Size(min = 3, max = 60) @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñ ]+$") String purpose
) {}