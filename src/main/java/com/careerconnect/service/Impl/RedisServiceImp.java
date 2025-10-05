package com.careerconnect.service.Impl;

import com.careerconnect.exception.RedisConnectionException;
import com.careerconnect.service.CacheService;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Service
public class RedisServiceImp implements CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisServiceImp(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void setKey(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (DataAccessException e) {
            throw new RedisConnectionException("Unable to connect to Redis");
        }
    }

    @Override
    public void setKey(String key, Object value, long timeout, TimeUnit timeUnit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
        } catch (DataAccessException e) {
            throw new RedisConnectionException("Unable to connect to Redis");
        }
    }

    @Override
    public Object getKey(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (DataAccessException e) {
            throw new RedisConnectionException("Unable to connect to Redis");
        }
    }

    @Override
    public void deleteKey(String key) {
        try {
            redisTemplate.delete(key);
        } catch (DataAccessException e) {
            throw new RedisConnectionException("Unable to connect to Redis");
        }
    }

    @Override
    public Object wrap(String key, Supplier<Object> supplier) {
        try {
            Object existing = getKey(key);
            if (existing != null) {
                return existing;
            }
            Object data = supplier.get();
            setKey(key, data);
            return data;
        } catch (DataAccessException e) {
            throw new RedisConnectionException("Unable to connect to Redis");
        }
    }
}
