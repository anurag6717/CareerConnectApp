package com.careerconnect.security.jwt;

import com.careerconnect.config.JwtConfig;
import com.careerconnect.enums.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtUtils {

    private final JwtConfig jwtConfig;

    @Value("${jwt.access.expiration}")
    private long jwtAccessExpirationInMs;


    @Value("${jwt.refresh.expiration}")
    private long jwtRefreashExpirationInMs;

    public JwtUtils(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    public long getAccessTokenExpiry() {
        return jwtAccessExpirationInMs;
    }

    public long getRefreshTokenExpiry() {
        return jwtRefreashExpirationInMs;
    }

    public String generateToken(TokenType tokenType, String subject, Map<String, ?> claims) {
        JwtConfig.TokenConfig tokenConfig = jwtConfig.getTokenConfigByType(tokenType);
        return Jwts
                .builder()
                .subject(subject)
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(new Date().getTime() + (tokenConfig.getExpiration() * 60 * 1000)))
                .signWith(getKey(tokenConfig.getSecret())
                )
                .compact();
    }

    private SecretKey getKey(String secretKey) {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }

    public Date getExpirationDateFromToken(TokenType tokenType, String token) {
        return getClaimFromToken(tokenType, token, Claims::getExpiration);
    }

    public <T> T getClaimFromToken(TokenType tokenType, String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(tokenType, token);
        return claimsResolver.apply(claims);
    }

    public Claims getAllClaimsFromToken(TokenType tokenType, String token) {
        JwtConfig.TokenConfig tokenConfig = jwtConfig.getTokenConfigByType(tokenType);
        return Jwts.parser()
                .verifyWith(getKey(tokenConfig.getSecret()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Map<String, String> getClaimsFromToken(TokenType tokenType, String token) {
        final Claims claims = getAllClaimsFromToken(tokenType, token);

        return Map.of(
                "subject", claims.getSubject(),
                "id", claims.get("id").toString()
        );
    }

    public String extractUserId(String token, TokenType tokenType) {
        return getClaimsFromToken(tokenType, token).get("id");
    }
}
