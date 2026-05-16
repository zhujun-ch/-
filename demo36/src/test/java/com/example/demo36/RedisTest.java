package com.example.demo36;

import com.example.demo36.entity.RedisUserInfo;
import com.example.demo36.util.RedisUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RedisTest {

    @Autowired
    private RedisUtil redisUtil;

    @Test
    void testRedisConnection() {
        // 测试Redis连接
        String testKey = "test:connection";
        String testValue = "Hello Redis!";

        // 存储值
        redisUtil.redisTemplate.opsForValue().set(testKey, testValue, 10, TimeUnit.SECONDS);

        // 获取值
        Object result = redisUtil.redisTemplate.opsForValue().get(testKey);

        // 验证
        assertNotNull(result);
        assertEquals(testValue, result);

        // 清理
        redisUtil.redisTemplate.delete(testKey);

        System.out.println("=== Redis连接测试通过 ===");
    }

    @Test
    void testSetAndGetToken() {
        // 测试存储Token
        String token = "test-token-12345";
        RedisUserInfo userInfo = new RedisUserInfo(1L, "admin", "ADMIN");

        // 存储Token和用户信息
        redisUtil.setToken(token, userInfo, 3600);

        // 验证存储成功
        assertTrue(redisUtil.hasToken(token));

        // 获取Token
        RedisUserInfo result = redisUtil.getTokenFromJson(token, RedisUserInfo.class);

        // 验证
        assertNotNull(result);
        assertEquals(userInfo.getUserId(), result.getUserId());
        assertEquals(userInfo.getUsername(), result.getUsername());
        assertEquals(userInfo.getRole(), result.getRole());

        // 清理
        redisUtil.deleteToken(token);

        System.out.println("=== Token存储和获取测试通过 ===");
    }

    @Test
    void testDeleteToken() {
        // 测试删除Token
        String token = "test-token-delete";
        RedisUserInfo userInfo = new RedisUserInfo(2L, "testuser", "USER");

        // 存储
        redisUtil.setToken(token, userInfo, 3600);
        assertTrue(redisUtil.hasToken(token));

        // 删除
        Boolean deleted = redisUtil.deleteToken(token);
        assertTrue(deleted);

        // 验证删除成功
        assertFalse(redisUtil.hasToken(token));

        System.out.println("=== Token删除测试通过 ===");
    }

    @Test
    void testExpire() {
        // 测试过期时间
        String token = "test-token-expire";
        String value = "test-value";

        // 存储并设置过期时间为5秒
        redisUtil.redisTemplate.opsForValue().set(token, value, 5, TimeUnit.SECONDS);

        // 立即获取
        assertTrue(redisUtil.hasToken(token));

        // 获取剩余时间
        Long expire = redisUtil.getExpire(token);
        assertTrue(expire > 0 && expire <= 5);

        // 清理
        redisUtil.deleteToken(token);

        System.out.println("=== 过期时间测试通过 ===");
    }



    @org.testng.annotations.Test
    void testSetObject() {
        // 测试存储普通对象
        String key = "test:object";
        RedisUserInfo userInfo = new RedisUserInfo(3L, "test", "ADMIN");

        // 存储对象
        redisUtil.set(key, userInfo, 3600);

        // 获取对象
        RedisUserInfo result = redisUtil.get(key, RedisUserInfo.class);

        // 验证
        assertNotNull(result);
        assertEquals(userInfo.getUserId(), result.getUserId());

        // 清理
        redisUtil.deleteToken(key);

        System.out.println("=== 存储对象测试通过 ===");
    }
}