package com.example.demo.dto;

import java.time.LocalDateTime;

public record AttachmentResponse(
  Long id,
  String fileName,
  String contentType,
  long sizeBytes,
  String uploadedBy,
  LocalDateTime createdAt
) {}
