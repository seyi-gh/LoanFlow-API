package com.example.demo.service;

import com.example.demo.dto.LoanApplicationRequest;
import org.springframework.stereotype.Service;

@Service
public class ScoringService {

  public int calculate(LoanApplicationRequest req) {
    int score = 0;

    double ratio = req.amount() / (req.monthlyIncome() * 12);
    if (ratio > 0.5)      score += 40;
    else if (ratio > 0.3) score += 20;
    else                  score += 5;

    if (req.employmentMonths() < 6)       score += 30;
    else if (req.employmentMonths() < 24) score += 15;
    else                                  score += 5;

    score += switch (req.purpose().toUpperCase()) {
      case "NEGOCIO"   -> 10;
      case "EDUCACION" -> 5;
      case "VIVIENDA"  -> 8;
      default          -> 20;
    };

    return Math.min(score, 100);
  }
}