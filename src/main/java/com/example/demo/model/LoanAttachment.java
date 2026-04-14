package com.example.demo.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "loan_attachments")
public class LoanAttachment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "application_id", nullable = false)
  private LoanApplication application;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "uploaded_by_id", nullable = false)
  private User uploadedBy;

  @Column(nullable = false)
  private String originalFileName;

  @Column(nullable = false, unique = true)
  private String storedFileName;

  @Column(nullable = false)
  private String contentType;

  @Column(nullable = false)
  private Long sizeBytes;

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}
