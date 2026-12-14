package com.dentalcloud.api.security.jwt;

import io.jsonwebtoken.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtGenerator {
  private final SecretKey key;
  private final SecureRandom random = new SecureRandom();

  public JwtGenerator(@Value("${JWT_SECRET}") String secret) {
    if (secret.length() < 48 || secret.chars().distinct().count() < 12)
      throw new IllegalStateException("Configura JWT_SECRET aleatorio");
    key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
  }

  public String token(UUID uid, UUID sid) {
    return Jwts.builder()
        .subject(uid.toString())
        .issuer("dentalcloud")
        .audience()
        .add("dentalcloud-api")
        .and()
        .id(sid.toString())
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + 900000))
        .signWith(key, Jwts.SIG.HS256)
        .compact();
  }

  public Claims read(String token) {
    return Jwts.parser()
        .verifyWith(key)
        .requireIssuer("dentalcloud")
        .requireAudience("dentalcloud-api")
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  public String opaque() {
    byte[] bytes = new byte[48];
    random.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  public String code() {
    return String.format(Locale.ROOT, "%06d", random.nextInt(1000000));
  }

  public String digest(String purpose, String value) {
    try {
      var mac = Mac.getInstance("HmacSHA256");
      mac.init(key);
      return HexFormat.of()
          .formatHex(mac.doFinal((purpose + ":" + value).getBytes(StandardCharsets.UTF_8)));
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    }
  }
}
