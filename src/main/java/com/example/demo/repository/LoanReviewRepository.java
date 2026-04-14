package com.example.demo.repository;

import com.example.demo.model.LoanReview;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanReviewRepository extends JpaRepository<LoanReview, Long> {}