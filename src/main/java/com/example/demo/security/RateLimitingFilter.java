package com.example.demo.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final ConcurrentHashMap<String, Deque<Long>> requestStore = new ConcurrentHashMap<>();

  private final int loginLimit;
  private final int registerLimit;
  private final int windowSeconds;

  public RateLimitingFilter(
    @Value("${app.security.rate-limit.login-attempts:10}") int loginLimit,
    @Value("${app.security.rate-limit.register-attempts:5}") int registerLimit,
    @Value("${app.security.rate-limit.window-seconds:60}") int windowSeconds
  ) {
    this.loginLimit = loginLimit;
    this.registerLimit = registerLimit;
    this.windowSeconds = windowSeconds;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    if (HttpMethod.OPTIONS.matches(request.getMethod())) {
      return true;
    }

    String path = request.getRequestURI();
    return !path.equals("/api/auth/login") && !path.equals("/api/auth/register");
  }

  @Override
  protected void doFilterInternal(
    HttpServletRequest request,
    HttpServletResponse response,
    FilterChain filterChain
  ) throws ServletException, IOException {
    String path = request.getRequestURI();
    int maxAllowed = path.equals("/api/auth/register") ? registerLimit : loginLimit;

    String ip = extractClientIp(request);
    String key = ip + "|" + path;

    long now = System.currentTimeMillis();
    long windowStart = now - (windowSeconds * 1000L);

    Deque<Long> timestamps = requestStore.computeIfAbsent(key, k -> new ArrayDeque<>());

    synchronized (timestamps) {
      while (!timestamps.isEmpty() && timestamps.peekFirst() < windowStart) {
        timestamps.pollFirst();
      }

      if (timestamps.size() >= maxAllowed) {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        objectMapper.writeValue(response.getOutputStream(), Map.of(
          "timestamp", Instant.now().toString(),
          "status", HttpStatus.TOO_MANY_REQUESTS.value(),
          "error", "Too Many Requests",
          "message", "Too many auth attempts. Please wait and try again.",
          "path", request.getRequestURI()
        ));
        return;
      }

      timestamps.addLast(now);
    }

    filterChain.doFilter(request, response);
  }

  private String extractClientIp(HttpServletRequest request) {
    String forwardedFor = request.getHeader("X-Forwarded-For");
    if (forwardedFor != null && !forwardedFor.isBlank()) {
      return forwardedFor.split(",")[0].trim();
    }
    String realIp = request.getHeader("X-Real-IP");
    if (realIp != null && !realIp.isBlank()) {
      return realIp.trim();
    }
    return request.getRemoteAddr();
  }
}
