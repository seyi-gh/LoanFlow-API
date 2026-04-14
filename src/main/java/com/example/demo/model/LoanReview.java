package com.example.demo.model;

import com.example.demo.enums.Decision;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "loan_reviews")
public class LoanReview {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "application_id", nullable = false)
  private LoanApplication application;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "analyst_id", nullable = false)
  private User analyst;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Decision decision;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @Column(nullable = false)
  private LocalDateTime reviewedAt = LocalDateTime.now();
}