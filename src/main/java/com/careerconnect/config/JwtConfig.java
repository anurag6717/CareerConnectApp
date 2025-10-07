package com.careerconnect.config;

import com.careerconnect.enums.TokenType;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfig {

    private TokenConfig refresh;

    private TokenConfig access;

    private EnumMap<TokenType, TokenConfig> tokenConfigMap;

    @PostConstruct
    private void init() {
        tokenConfigMap = new EnumMap<>(TokenType.class);
        tokenConfigMap.put(TokenType.REFRESH_TOKEN, refresh);
        tokenConfigMap.put(TokenType.ACCESS_TOKEN, access);
    }

    public TokenConfig getTokenConfigByType(TokenType tokenType) {
        return tokenConfigMap.get(tokenType);
    }

    @Data
    public static class TokenConfig {
        private String secret;
        private long expiration;
    }
}
