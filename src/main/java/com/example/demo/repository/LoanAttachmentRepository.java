package com.example.demo.repository;

import com.example.demo.model.LoanAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanAttachmentRepository extends JpaRepository<LoanAttachment, Long> {
  List<LoanAttachment> findByApplicationIdOrderByCreatedAtDesc(Long applicationId);
}
