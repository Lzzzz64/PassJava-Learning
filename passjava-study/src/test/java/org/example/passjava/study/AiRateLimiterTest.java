package org.example.passjava.study;

import org.example.passjava.study.component.AiRateLimiter;
import org.example.passjava.study.config.AiRateLimitPropertiesConfig;
import org.example.passjava.study.enums.AiAction;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;


@ActiveProfiles("test")
@SpringBootTest(properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.cloud.nacos.config.enabled=false",
        "app.jwt.secret=U8DDPRiGakUDEwVRjxxRkMP1c1RfYj0W8SmE+InP83c="
})
class AiRateLimiterTest {

    @Autowired
    private AiRateLimiter aiRateLimiter;

    @Autowired
    private AiRateLimitPropertiesConfig properties;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void testConcurrentRateLimit() throws Exception {

        Long userId = ThreadLocalRandom.current()
                .nextLong(
                        1_000_000_000L,
                        9_000_000_000L
                );

        String key =
                "passjava:ai:limit:advisor:"
                        + userId;

        int totalRequests = 20;

        int limit = properties.getAdvisorLimit();

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        CountDownLatch startLatch =
                new CountDownLatch(1);

        AtomicInteger success =
                new AtomicInteger(0);

        AtomicInteger rejected =
                new AtomicInteger(0);

        List<Future<?>> futures =
                new ArrayList<>();

        try {

            // 1. 构建并发请求任务
            for (int i = 0; i < totalRequests; i++) {

                futures.add(executor.submit(() -> {

                    startLatch.await();

                    try {

                        aiRateLimiter.checkAndConsume(
                                userId,
                                AiAction.ADVISOR
                        );

                        success.incrementAndGet();

                    } catch (ResponseStatusException e) {

                        if (e.getStatusCode().value() == 429) {

                            rejected.incrementAndGet();

                        } else {

                            throw e;
                        }
                    }

                    return null;
                }));
            }

            // 2. 开始并发测试
            startLatch.countDown();

            // 3. 等待请求执行完成
            for (Future<?> future : futures) {

                future.get(
                        30,
                        TimeUnit.SECONDS
                );
            }

            // 4. 获取Redis计数
            String currentCount =
                    redisTemplate.opsForValue()
                            .get(key);

            Long ttl =
                    redisTemplate.getExpire(
                            key,
                            TimeUnit.SECONDS
                    );

            // 5. 验证限流结果
            assertEquals(
                    Math.min(limit, totalRequests),
                    success.get()
            );

            assertEquals(
                    totalRequests
                            - Math.min(limit, totalRequests),
                    rejected.get()
            );

            assertEquals(
                    String.valueOf(
                            Math.min(limit, totalRequests)
                    ),
                    currentCount
            );

            // 验证存在过期时间
            assertNotNull(ttl);

            assertTrue(
                    ttl >= 0
                            && ttl <= properties.getWindowSeconds()
            );

            System.out.println(
                    "配置限额：" + limit
            );

            System.out.println(
                    "允许请求：" + success.get()
            );

            System.out.println(
                    "拒绝请求：" + rejected.get()
            );

            System.out.println(
                    "Redis计数：" + currentCount
            );

            System.out.println(
                    "剩余TTL：" + ttl
            );

        } finally {

            executor.shutdownNow();

            executor.awaitTermination(
                    30,
                    TimeUnit.SECONDS
            );

            // 清理本次测试Key
            redisTemplate.delete(key);
        }
    }

    @Test
    void testRateLimitExpiration() throws Exception {

        Long userId = ThreadLocalRandom.current()
                .nextLong(
                        1_000_000_000L,
                        9_000_000_000L
                );

        String key =
                "passjava:ai:limit:advisor:"
                        + userId;

        try {

            // 第一次调用
            aiRateLimiter.checkAndConsume(
                    userId,
                    AiAction.ADVISOR
            );

            assertEquals(
                    "1",
                    redisTemplate.opsForValue().get(key)
            );

            // 缩短TTL，避免测试等待60秒
            redisTemplate.expire(
                    key,
                    1,
                    TimeUnit.SECONDS
            );

            // 等待Key过期，最多5秒
            long deadline =
                    System.nanoTime()
                            + TimeUnit.SECONDS.toNanos(5);

            while (
                    Boolean.TRUE.equals(
                            redisTemplate.hasKey(key)
                    )
                            && System.nanoTime() < deadline
            ) {

                Thread.sleep(100);
            }

            // 确认Key已过期
            assertFalse(
                    Boolean.TRUE.equals(
                            redisTemplate.hasKey(key)
                    )
            );

            // 再次调用，重新创建计数器
            aiRateLimiter.checkAndConsume(
                    userId,
                    AiAction.ADVISOR
            );

            assertEquals(
                    "1",
                    redisTemplate.opsForValue().get(key)
            );

            System.out.println(
                    "Redis限流窗口恢复测试通过"
            );

        } finally {

            redisTemplate.delete(key);
        }
    }
}