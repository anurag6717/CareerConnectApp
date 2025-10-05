package com.careerconnect.service;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public interface CacheService {
    void setKey(String key, Object value);

    void setKey(String key, Object value, long timeout, TimeUnit timeUnit);

    Object getKey(String key);

    void deleteKey(String key);

    Object wrap(String key, Supplier<Object> supplier);
}