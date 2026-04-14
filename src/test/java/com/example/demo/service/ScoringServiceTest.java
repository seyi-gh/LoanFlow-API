package com.example.demo.service;

import com.example.demo.dto.LoanApplicationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoringServiceTest {

  private ScoringService scoringService;

  @BeforeEach
  void setUp() {
    scoringService = new ScoringService();
  }

  @Test
  void debeRetornarAutoApproved_cuandoScoreEsBajo() {
    // ratio bajo (5) + empleo estable (5) + EDUCACION (5) = 15 → AUTO_APPROVED
    LoanApplicationRequest req = new LoanApplicationRequest(
      1000, 2000, 36, "EDUCACION"
    );
    int score = scoringService.calculate(req);
    assertTrue(score <= 30, "Score debería ser <= 30, fue: " + score);
  }

  @Test
  void debeRetornarAutoRejected_cuandoScoreEsAlto() {
    // ratio alto (40) + empleo inestable (30) + propósito desconocido (20) = 90 → AUTO_REJECTED
    LoanApplicationRequest req = new LoanApplicationRequest(
      50000, 1000, 2, "OTRO"
    );
    int score = scoringService.calculate(req);
    assertTrue(score >= 70, "Score debería ser >= 70, fue: " + score);
  }

  @Test
  void debeRetornarPending_cuandoScoreEsMedio() {
    // ratio medio (20) + empleo medio (15) + EDUCACION (5) = 40 → PENDING
    LoanApplicationRequest req = new LoanApplicationRequest(
      5000, 1000, 18, "EDUCACION"
    );
    int score = scoringService.calculate(req);
    assertTrue(score > 30 && score < 70, "Score debería estar entre 30 y 70, fue: " + score);
  }

  @Test
  void scorePorPropositoVivienda_debeSerMenorQueOtro() {
    LoanApplicationRequest vivienda = new LoanApplicationRequest(5000, 1000, 18, "VIVIENDA");
    LoanApplicationRequest otro    = new LoanApplicationRequest(5000, 1000, 18, "OTRO");
    assertTrue(
      scoringService.calculate(vivienda) < scoringService.calculate(otro),
      "VIVIENDA debería tener menor riesgo que propósito desconocido"
    );
  }

  @Test
  void scoreNuncaDebeSuperar100() {
    LoanApplicationRequest req = new LoanApplicationRequest(
      999999, 100, 0, "OTRO"
    );
    int score = scoringService.calculate(req);
    assertTrue(score <= 100, "El score nunca debe superar 100, fue: " + score);
  }

  @Test
  void empleoMenorA6Meses_debeAgregarMasPuntos() {
    LoanApplicationRequest inestable = new LoanApplicationRequest(5000, 1000, 3, "EDUCACION");
    LoanApplicationRequest estable   = new LoanApplicationRequest(5000, 1000, 36, "EDUCACION");
    assertTrue(
      scoringService.calculate(inestable) > scoringService.calculate(estable),
      "Empleo < 6 meses debería tener mayor riesgo"
    );
  }
}