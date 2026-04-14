package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.enums.LoanStatus;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {

  private final LoanApplicationRepository loanRepo;
  private final UserRepository userRepo;
  private final ScoringService scoringService;
  private final LoanReviewRepository reviewRepo;

  public LoanApplicationResponse create(String email, LoanApplicationRequest req) {
    User user = userRepo.findByEmailIgnoreCase(email)
      .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    int score = scoringService.calculate(req);
    LoanStatus status = resolveStatus(score);

    LoanApplication loan = new LoanApplication();
    loan.setUser(user);
    loan.setAmount(req.amount());
    loan.setMonthlyIncome(req.monthlyIncome());
    loan.setEmploymentMonths(req.employmentMonths());
    loan.setPurpose(req.purpose().toUpperCase());
    loan.setRiskScore(score);
    loan.setStatus(status);

    return toResponse(loanRepo.save(loan));
  }

  public List<LoanApplicationResponse> getMyLoans(String email) {
    User user = userRepo.findByEmailIgnoreCase(email)
      .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    return loanRepo.findByUserId(user.getId())
      .stream().map(this::toResponse).toList();
  }

  public LoanApplicationResponse getById(Long id, String email) {
    LoanApplication loan = loanRepo.findById(id)
      .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));
    if (!loan.getUser().getEmail().equals(email)) {
      throw new RuntimeException("Sin acceso a esta solicitud");
    }
    return toResponse(loan);
  }

  public List<LoanApplicationResponse> getPending() {
    return loanRepo.findByStatus(LoanStatus.PENDING)
      .stream().map(this::toResponse).toList();
  }

  public LoanApplicationResponse getByIdAsAnalyst(Long id) {
    return toResponse(loanRepo.findById(id)
      .orElseThrow(() -> new RuntimeException("Solicitud no encontrada")));
  }

  public LoanApplicationResponse review(Long id, String analystEmail, LoanReviewRequest req) {
    LoanApplication loan = loanRepo.findById(id)
      .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));

    if (loan.getStatus() != LoanStatus.PENDING) {
      throw new RuntimeException("Solo se pueden revisar solicitudes en estado PENDING");
    }

    User analyst = userRepo.findByEmailIgnoreCase(analystEmail)
      .orElseThrow(() -> new RuntimeException("Analista no encontrado"));

    LoanReview loanReview = new LoanReview();
    loanReview.setApplication(loan);
    loanReview.setAnalyst(analyst);
    loanReview.setDecision(req.decision());
    loanReview.setNotes(req.notes());

    loan.setStatus(
      req.decision().name().equals("APPROVE") ? LoanStatus.APPROVED : LoanStatus.REJECTED
    );

    reviewRepo.save(loanReview);
    return toResponse(loanRepo.save(loan));
  }

  private LoanStatus resolveStatus(int score) {
    if (score <= 30) return LoanStatus.AUTO_APPROVED;
    if (score >= 70) return LoanStatus.AUTO_REJECTED;
    return LoanStatus.PENDING;
  }

  private LoanApplicationResponse toResponse(LoanApplication l) {
    return new LoanApplicationResponse(
      l.getId(), l.getAmount(), l.getMonthlyIncome(),
      l.getEmploymentMonths(), l.getPurpose(),
      l.getRiskScore(), l.getStatus(), l.getCreatedAt()
    );
  }
}