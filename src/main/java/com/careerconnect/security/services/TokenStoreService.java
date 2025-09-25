package com.careerconnect.security.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class TokenStoreService {

    private final RedisTemplate<String, String> redisTemplate;

    public void storeToken(String token, String userId, long expiryMillis) {
        redisTemplate.opsForValue().set(token, userId, expiryMillis, TimeUnit.MILLISECONDS);
    }

    public boolean isTokenValid(String token) {
        return redisTemplate.hasKey(token);
    }

    public void removeToken(String token) {
        redisTemplate.delete(token);
    }
}
