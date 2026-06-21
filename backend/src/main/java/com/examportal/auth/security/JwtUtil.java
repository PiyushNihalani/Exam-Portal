package com.examportal.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
@Slf4j
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    public SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String uuid, String role, String email, String name) {
        return Jwts.builder()
                .subject(uuid)
                .claim("role",  role)
                .claim("email", email)
                .claim("name",  name)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUuid(String token)  { return extractAllClaims(token).getSubject(); }
    public String extractRole(String token)  { return extractAllClaims(token).get("role",  String.class); }
    public String extractEmail(String token) { return extractAllClaims(token).get("email", String.class); }

    public boolean validateToken(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (ExpiredJwtException    e) { log.warn("JWT expired: {}",    e.getMessage()); }
          catch (MalformedJwtException  e) { log.warn("JWT malformed: {}",  e.getMessage()); }
          catch (UnsupportedJwtException e){ log.warn("JWT unsupported: {}",e.getMessage()); }
          catch (Exception              e) { log.warn("JWT error: {}",      e.getMessage()); }
        return false;
    }
}
