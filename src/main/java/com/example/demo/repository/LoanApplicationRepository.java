package com.example.demo.repository;

import com.example.demo.model.LoanApplication;
import com.example.demo.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
  List<LoanApplication> findByUserId(Long userId);
  List<LoanApplication> findByStatus(LoanStatus status);
}