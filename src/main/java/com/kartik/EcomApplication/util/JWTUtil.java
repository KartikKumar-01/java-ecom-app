package com.kartik.EcomApplication.util;

import com.kartik.EcomApplication.auth.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
public class JWTUtil {
    @Value("${jwt.access_expiration}")
    private long ACCESS_EXPIRATION_TIME;
    @Value("${jwt.refresh_expiration}")
    private long REFRESH_EXPIRATION_TIME;

    @Value("${jwt.secret}")
    private String SECRET;
    private SecretKey key;

    @PostConstruct
    public void init() {
        key = Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public String generateAccessToken(UUID userId, String email, List<String> roles){
        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("roles", roles)
                .claim("tokenType", "ACCESS")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ACCESS_EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(UUID userId){
        return Jwts.builder()
                .subject(userId.toString())
                .claim("tokenType", "REFRESH")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    public Claims extractClaims(String token){
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUserId(String token){
        return extractClaims(token).getSubject();
    }

    public String extractEmail(String token){
        return extractClaims(token)
                .get("email", String.class);
    }

    public boolean isAccessToken(String token) {

        Claims claims = extractClaims(token);

        return "ACCESS".equals(claims.get("tokenType", String.class));
    }

    public boolean isRefreshToken(String token) {

        Claims claims = extractClaims(token);

        return "REFRESH".equals(claims.get("tokenType", String.class));
    }

    public boolean validateAccessToken(UUID userId, UserDetails userDetails, String token) {
        User user = (User) userDetails;
        return userId.equals(user.getId()) && user.getEmail().equals(extractEmail(token)) && !isTokenExpired(token);
    }
    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

}
