package com.careerconnect.security.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class TokenStoreService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String TOKEN_PREFIX = "user_tokens:";

    public void storeToken(String userId, String tokenType, String token, long expiryMillis) {
        String redisKey = TOKEN_PREFIX + userId;
        redisTemplate.opsForHash().put(redisKey, tokenType, token);
        redisTemplate.expire(redisKey, expiryMillis, TimeUnit.MILLISECONDS);
    }

    public void removeAllTokens(String userId) {
                    String redisKey = TOKEN_PREFIX + userId;
        redisTemplate.delete(redisKey);
    }

    public boolean isTokenValid(String token) {
        Set<String> keys = redisTemplate.keys(TOKEN_PREFIX + "*");
        if (keys != null) {
            for (String key : keys) {
                if (redisTemplate.opsForHash().values(key).contains(token)) {
                    return true;
                }
            }
        }
        return false;
    }
}

