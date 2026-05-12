package com.example.demo36.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {

    @Autowired
    public RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 存储Token到Redis
     * @param token Redis key (token)
     * @param value Redis value (用户信息JSON)
     * @param expireTime 过期时间（秒）
     */
    public void setToken(String token, Object value, long expireTime) {
        try {
            redisTemplate.opsForValue().set(token, value, expireTime, TimeUnit.SECONDS);
        } catch (DataAccessException e) {
            // Redis is optional for local development; JWT remains the source of truth.
        }
    }

    /**
     * 从Redis获取Token对应的值
     * @param token Redis key
     * @return 存储的用户信息
     */
    public Object getToken(String token) {
        return redisTemplate.opsForValue().get(token);
    }

    /**
     * 从Redis获取Token对应的值（转换为指定类型）
     * @param token Redis key
     * @param clazz 目标类型
     * @param <T> 泛型
     * @return 转换后的对象
     */
    @SuppressWarnings("unchecked")
    public <T> T getToken(String token, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(token);
        if (value != null && clazz.isInstance(value)) {
            return (T) value;
        }
        return null;
    }

    /**
     * 从Redis获取Token对应的值（JSON字符串解析为对象）
     * @param token Redis key
     * @param clazz 目标类型
     * @param <T> 泛型
     * @return 转换后的对象
     */
    public <T> T getTokenFromJson(String token, Class<T> clazz) {
        Object value;
        try {
            value = redisTemplate.opsForValue().get(token);
        } catch (DataAccessException e) {
            return null;
        }
        if (value == null) {
            return null;
        }
        try {
            String jsonStr;
            if (value instanceof String) {
                jsonStr = (String) value;
            } else {
                jsonStr = objectMapper.writeValueAsString(value);
            }
            return objectMapper.readValue(jsonStr, clazz);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 删除Token
     * @param token Redis key
     * @return 是否删除成功
     */
    public Boolean deleteToken(String token) {
        try {
            return redisTemplate.delete(token);
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * 判断Token是否存在
     * @param token Redis key
     * @return 是否存在
     */
    public Boolean hasToken(String token) {
        try {
            return redisTemplate.hasKey(token);
        } catch (DataAccessException e) {
            return true;
        }
    }

    /**
     * 设置过期时间
     * @param key Redis key
     * @param timeout 过期时间（秒）
     * @return 是否设置成功
     */
    public Boolean expire(String key, long timeout) {
        return redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 获取剩余过期时间
     * @param key Redis key
     * @return 剩余过期时间（秒），-1表示永久，-2表示不存在
     */
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /**
     * 存储对象到Redis（JSON格式）
     * @param key Redis key
     * @param value 存储的对象
     * @param expireTime 过期时间（秒）
     */
    public void set(String key, Object value, long expireTime) {
        try {
            String jsonStr = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, jsonStr, expireTime, TimeUnit.SECONDS);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    /**
     * 从Redis获取对象（JSON格式）
     * @param key Redis key
     * @param clazz 目标类型
     * @param <T> 泛型
     * @return 转换后的对象
     */
    public <T> T get(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        try {
            String jsonStr = value instanceof String ? (String) value : objectMapper.writeValueAsString(value);
            return objectMapper.readValue(jsonStr, clazz);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }
}
