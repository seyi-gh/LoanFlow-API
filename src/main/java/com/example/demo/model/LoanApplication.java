package com.example.demo.model;

import com.example.demo.enums.LoanStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "loan_applications")
public class LoanApplication {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(nullable = false)
  private Double amount;

  @Column(nullable = false)
  private Double monthlyIncome;

  @Column(nullable = false)
  private Integer employmentMonths;

  @Column(nullable = false)
  private String purpose;

  @Column(nullable = false)
  private Integer riskScore;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private LoanStatus status;

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}