package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.enums.LoanStatus;
import com.example.demo.enums.Role;
import com.example.demo.model.User;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

  private final UserRepository userRepo;
  private final LoanApplicationRepository loanRepo;

  public List<UserResponse> getAllUsers() {
    return userRepo.findAll()
      .stream()
      .map(u -> new UserResponse(u.getId(), u.getEmail(), u.getRole(), u.getCreatedAt()))
      .toList();
  }

  public UserResponse changeRole(Long userId, ChangeRoleRequest req, String actingAdminEmail) {
    User user = userRepo.findById(userId)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

    if (user.getEmail().equalsIgnoreCase(actingAdminEmail)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes cambiar tu propio rol");
    }

    if (user.getRole() == Role.ADMIN && req.role() != Role.ADMIN) {
      long adminCount = userRepo.countByRole(Role.ADMIN);
      if (adminCount <= 1) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes quitar el ultimo ADMIN del sistema");
      }
    }

    user.setRole(req.role());
    userRepo.save(user);
    return new UserResponse(user.getId(), user.getEmail(), user.getRole(), user.getCreatedAt());
  }

  public StatsResponse getStats() {
    long total = loanRepo.count();

    long pendientes = loanRepo.findByStatus(LoanStatus.PENDING).size();

    long aprobadas = loanRepo.findByStatus(LoanStatus.APPROVED).size()
      + loanRepo.findByStatus(LoanStatus.AUTO_APPROVED).size();

    long rechazadas = loanRepo.findByStatus(LoanStatus.REJECTED).size()
      + loanRepo.findByStatus(LoanStatus.AUTO_REJECTED).size();

    double montoPromedio = loanRepo.findAll()
      .stream()
      .mapToDouble(l -> l.getAmount())
      .average()
      .orElse(0.0);

    return new StatsResponse(total, pendientes, aprobadas, rechazadas,
      Math.round(montoPromedio * 100.0) / 100.0);
  }
}