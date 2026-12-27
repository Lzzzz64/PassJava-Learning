package org.example.passjava.study.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.client.RedisException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Supplier;

@Slf4j
@Component
public class AiConversationLock {
    @Autowired
    private RedissonClient redissonClient;

    public <T> T execute(
            Long userId,
            String conversationId,
            Supplier<T> action
    ) {

        // 1. 构造会话锁Key
        String lockKey =
                "passjava:ai:lock:conversation:"
                        + userId
                        + ":"
                        + conversationId;

        // 2. 获取分布式锁对象
        RLock lock =
                redissonClient.getLock(lockKey);

        // 3. 尝试获取锁
        boolean acquired;

        try {

            acquired = lock.tryLock();

        } catch (RedisException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI服务暂不可用",
                    e
            );
        }

        // 4. 获取失败直接拒绝
        if (!acquired) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "当前会话正在处理中，请稍后重试"
            );
        }

        try {

            // 5. 执行业务逻辑
            return action.get();

        } finally {

            // 6. 释放当前线程持有的锁
            try {

                if (lock.isHeldByCurrentThread()) {

                    lock.unlock();
                }

            } catch (RedisException |
                     IllegalMonitorStateException e) {

                log.error(
                        "AI会话锁释放异常: {}",
                        lockKey,
                        e
                );
            }
        }
    }
}