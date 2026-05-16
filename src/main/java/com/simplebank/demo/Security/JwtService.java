package com.simplebank.demo.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    private final String secret;

    public JwtService(@Value("${app.jwt.secret}") String secret) {
        this.secret = secret;
    }

    public String generateToken(String email) {

        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis() + 1000 * 60 * 60)
                )
                .signWith(
                        SignatureAlgorithm.HS256,
                        getSignKey()
                )
                .compact();
    }

    private Key getSignKey() {
        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
        }

    public String extractEmail(String token) {

        Claims claims = Jwts.parser()
                .setSigningKey(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

        public boolean isTokenValid(String token, String email) {
                String extractedEmail = extractEmail(token);
                return (extractedEmail.equals(email) && !isTokenExpired(token));
        }

        private boolean isTokenExpired(String token) {
                Claims claims = Jwts.parser()
                        .setSigningKey(getSignKey())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                return claims.getExpiration().before(new Date());
        }
}
