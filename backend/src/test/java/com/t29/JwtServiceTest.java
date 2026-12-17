package com.t29;

import static org.junit.jupiter.api.Assertions.*;

import com.t29.entity.User;
import com.t29.security.JwtService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
  String secret() {
    byte[] bytes = new byte[48];
    new SecureRandom().nextBytes(bytes);
    return Base64.getEncoder().encodeToString(bytes);
  }

  @Test
  void exampleSecretsAndInvalidLifetimesCannotIssueTokens() {
    assertThrows(IllegalArgumentException.class,
        () -> new JwtService("REPLACE_WITH_RANDOM_SECRET_AT_LEAST_32_BYTES", 120));
    assertThrows(IllegalArgumentException.class, () -> new JwtService(" ".repeat(40), 120));
    assertThrows(IllegalArgumentException.class, () -> new JwtService(secret(), 0));
    assertThrows(IllegalArgumentException.class, () -> new JwtService(secret(), Long.MAX_VALUE));
  }

  @Test
  void issuedTokenContainsIdAndCredentialVersion() {
    var jwt = new JwtService(secret(), 120);
    User user = new User();
    user.setId(2L);
    user.setTokenVersion(3);
    var claims = jwt.parse(jwt.issue(user));
    assertEquals("2", claims.getSubject());
    assertEquals(3, claims.get("ver", Integer.class));
  }

  @Test
  void expiredTokenIsRejected() {
    String key = secret();
    var jwt = new JwtService(key, 120);
    String token =
        Jwts.builder()
            .issuer("t29")
            .subject("2")
            .claim("ver", 0)
            .expiration(new Date(System.currentTimeMillis() - 60000))
            .signWith(Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8)))
            .compact();
    assertThrows(ExpiredJwtException.class, () -> jwt.parse(token));
  }

  @Test
  void foreignSignatureIsRejected() {
    User user = new User();
    user.setId(2L);
    user.setTokenVersion(0);
    var expected = new JwtService(secret(), 120);
    var foreign = new JwtService(secret(), 120);
    assertThrows(JwtException.class, () -> expected.parse(foreign.issue(user)));
  }
}
