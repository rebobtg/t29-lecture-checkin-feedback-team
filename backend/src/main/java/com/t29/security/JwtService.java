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
    if (secret.isBlank() || secret.strip().startsWith("REPLACE_")
        || secret.getBytes(StandardCharsets.UTF_8).length < 32)
      throw new IllegalArgumentException("请设置独立的 JWT_SECRET，长度至少为 32 字节");
    if (minutes <= 0 || minutes > (Long.MAX_VALUE - System.currentTimeMillis()) / 60000L)
      throw new IllegalArgumentException("TOKEN_MINUTES 必须是有效的正整数分钟数");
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
