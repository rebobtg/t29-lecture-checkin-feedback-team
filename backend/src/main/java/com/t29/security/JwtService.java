package com.t29.security;

import com.t29.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {
  private final SecretKey key;
  private final long minutes;

  public JwtService(
      @Value("${app.jwt-secret}") String secret, @Value("${app.token-minutes}") long minutes) {
    if (secret.getBytes(StandardCharsets.UTF_8).length < 32)
      throw new IllegalArgumentException("JWT_SECRET 至少需要32字节");
    key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.minutes = minutes;
  }

  public String issue(User u) {
    return Jwts.builder()
        .issuer("t29")
        .subject(u.getId().toString())
        .claim("ver", u.getTokenVersion())
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + minutes * 60000))
        .signWith(key)
        .compact();
  }

  public Claims parse(String token) {
    return Jwts.parser()
        .verifyWith(key)
        .requireIssuer("t29")
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }
}
