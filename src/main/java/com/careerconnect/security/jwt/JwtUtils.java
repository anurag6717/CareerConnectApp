package com.careerconnect.security.jwt;


import com.careerconnect.entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class JwtUtils {

    @Value("${jwt.access.secret}")
    private String jwtSecretKey;

    @Value("${jwt.access.expiration}")
    private long jwtAccessExpirationInMs;


    @Value("${jwt.refresh.expiration}")
    private long jwtRefreashExpirationInMs;

    public long getAccessTokenExpiry() {
        return jwtAccessExpirationInMs;
    }

    public long getRefreshTokenExpiry() {
        return jwtRefreashExpirationInMs;
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user) {
        List<String> roles = user.getUserRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("id", user.getId())
                .claim("roles", roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtAccessExpirationInMs))
                .signWith(getSecretKey())
                .compact();
    }


    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtRefreashExpirationInMs))
                .signWith(getSecretKey())
                .compact();
    }

    public Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String getUserEmailFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        return claims.getSubject();
    }

    public boolean isTokenExpired(String token) {
        return getAllClaimsFromToken(token).getExpiration().before(new Date());
    }

    public Map<String, String> getClaimsFromToken(String token) {
        final Claims claims = getAllClaimsFromToken(token);
        String id = claims.get("id") != null ? claims.get("id").toString() : null;

        return Map.of(
                "subject", claims.getSubject(),
                "id", id
        );
    }
    public String getSubjectFromToken(String token) {
        return getAllClaimsFromToken(token).getSubject();
    }

    public String getIdFromToken(String token) {
        Object id = getAllClaimsFromToken(token).get("id");
        return id != null ? id.toString() : null;
    }


}
