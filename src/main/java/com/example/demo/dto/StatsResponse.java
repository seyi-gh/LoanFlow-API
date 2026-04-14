package com.example.demo.dto;

public record StatsResponse(
  long total,
  long pendientes,
  long aprobadas,
  long rechazadas,
  double montoPromedio
) {}