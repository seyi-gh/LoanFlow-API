package com.example.demo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

  private final SecretKey key;
  private final long expiration;
  private final String issuer;

  public JwtUtil(
    @Value("${app.jwt.secret}") String secret,
    @Value("${app.jwt.expiration}") long expiration,
    @Value("${app.jwt.issuer:loanflow-api}") String issuer
  ) {
    byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    if (keyBytes.length < 32) {
      throw new IllegalStateException("app.jwt.secret must be at least 32 bytes long.");
    }
    this.key = Keys.hmacShaKeyFor(keyBytes);
    this.expiration = expiration;
    this.issuer = issuer;
  }

  public String generateToken(String email, String role) {
    return Jwts.builder()
      .subject(email)
      .issuer(issuer)
      .claim("role", role)
      .issuedAt(new Date())
      .expiration(new Date(System.currentTimeMillis() + expiration))
      .signWith(key)
      .compact();
  }

  public String extractEmail(String token) {
    return parseClaims(token).getSubject();
  }

  public String extractRole(String token) {
    return parseClaims(token).get("role", String.class);
  }

  public boolean isValid(String token) {
    try {
      Claims claims = parseClaims(token);
      String subject = claims.getSubject();
      String role = claims.get("role", String.class);
      String tokenIssuer = claims.getIssuer();
      return subject != null && !subject.isBlank()
        && role != null && !role.isBlank()
        && issuer.equals(tokenIssuer);
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }

  public long getExpiration() {
    return expiration;
  }

  private Claims parseClaims(String token) {
    return Jwts.parser()
      .verifyWith(key)
      .build()
      .parseSignedClaims(token)
      .getPayload();
  }
}