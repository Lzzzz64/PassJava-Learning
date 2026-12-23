package org.example.passjava.study.component;

import lombok.extern.slf4j.Slf4j;

import org.example.passjava.study.config.AiRateLimitPropertiesConfig;
import org.example.passjava.study.enums.AiAction;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Slf4j
@Component
public class AiRateLimiter {

    private final static String KEY_PREFIX =
            "passjava:ai:limit:";

    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    @Qualifier("aiRateLimitScript")
    private DefaultRedisScript<Long> script;
    @Autowired
    private AiRateLimitPropertiesConfig properties;

    // ==========================================
    // 1. 检查请求频率
    // ==========================================

    public void checkAndConsume(
            Long userId,
            AiAction action
    ) {

        // 1. 构建Redis Key
        String key = buildKey(userId, action);

        // 2. 获取限流配置
        int limit = properties.getLimit(action);

        int expireSeconds =
                properties.getWindowSeconds();

        Long result;

        try {

            // 3. 执行Lua脚本
            result = redisTemplate.execute(

                    script,

                    List.of(key),

                    String.valueOf(limit),

                    String.valueOf(expireSeconds)
            );

        } catch (DataAccessException e) {

            log.error(
                    "AI限流检查失败，userId={}, action={}",
                    userId,
                    action,
                    e
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI服务暂时不可用，请稍后再试",
                    e
            );
        }

        // 4. 判断脚本结果是否正常
        if (result == null
                || (result != 0L && result != 1L)) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI限流服务响应异常"
            );
        }

        // 5. 超过请求限制
        if (result == 0L) {

            log.warn(
                    "AI请求被限流，userId={}, action={}, limit={}",
                    userId,
                    action,
                    limit
            );

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,

                    action.getDescription()
                            + "请求过于频繁，请稍后再试"
            );
        }
    }

    // ==========================================
    // 2. 构建Redis Key
    // ==========================================

    private String buildKey(
            Long userId,
            AiAction action
    ) {

        return KEY_PREFIX

                + action.name()
                .toLowerCase(Locale.ROOT)

                + ":"

                + userId;
    }
}