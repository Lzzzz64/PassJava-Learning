package org.example.passjava;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.example.passjava.study.PassjavaStudyApplication;
import org.example.passjava.study.component.AiQuotaInitializer;
import org.example.passjava.study.entity.SmsAiDailyUsage;
import org.example.passjava.study.entity.SmsAiUserQuota;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.mapper.SmsAiDailyUsageMapper;
import org.example.passjava.study.mapper.SmsAiUserQuotaMapper;

import org.example.passjava.study.service.SmsAiDailyUsageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = PassjavaStudyApplication.class, properties = {
                "spring.cloud.nacos.discovery.enabled=false",
                "spring.cloud.nacos.config.enabled=false",
                "app.jwt.secret=U8DDPRiGakUDEwVRjxxRkMP1c1RfYj0W8SmE+InP83c="
        })
class AiQuotaServiceTest {
    @Autowired
    private SmsAiDailyUsageService smsAiDailyUsageService;

    @Autowired
    private AiQuotaInitializer initializer;

    @Autowired
    private SmsAiUserQuotaMapper userQuotaMapper;

    @Autowired
    private SmsAiDailyUsageMapper dailyUsageMapper;

    @Autowired
    @Qualifier("aiQuotaClock")
    private Clock aiQuotaClock;

    @Test
    void testConcurrentConsume() throws Exception {

        Long userId = ThreadLocalRandom.current()
                .nextLong(
                        1_000_000_000L,
                        9_000_000_000L
                );

        LocalDate today = LocalDate.now(aiQuotaClock);

        int totalRequests = 20;

        int customLimit = 7;

        AtomicInteger success = new AtomicInteger(0);

        AtomicInteger rejected = new AtomicInteger(0);

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        CountDownLatch startLatch =
                new CountDownLatch(1);

        List<Future<?>> futures = new ArrayList<>();

        try {

            // ==================================
            // 1. 初始化用户额度
            // ==================================

            initializer.initUserQuota(userId);

            // ==================================
            // 2. 模拟管理员修改额度为7次
            // ==================================

            userQuotaMapper.update(
                    null,
                    new LambdaUpdateWrapper<SmsAiUserQuota>()
                            .eq(
                                    SmsAiUserQuota::getUserId,
                                    userId
                            )
                            .set(
                                    SmsAiUserQuota::getAdvisorLimit,
                                    customLimit
                            )
            );

            // ==================================
            // 3. 创建20个并发任务
            // ==================================

            for (int i = 0; i < totalRequests; i++) {

                futures.add(executor.submit(() -> {

                    startLatch.await();

                    try {

                        smsAiDailyUsageService.consume(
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

            // ==================================
            // 4. 开始执行并等待完成
            // ==================================

            startLatch.countDown();

            for (Future<?> future : futures) {

                future.get(30, TimeUnit.SECONDS);
            }

            // ==================================
            // 5. 查询最终使用记录
            // ==================================

            SmsAiDailyUsage usage =
                    dailyUsageMapper.selectOne(
                            new LambdaQueryWrapper<SmsAiDailyUsage>()
                                    .eq(
                                            SmsAiDailyUsage::getUserId,
                                            userId
                                    )
                                    .eq(
                                            SmsAiDailyUsage::getUsageDate,
                                            today
                                    )
                    );

            assertNotNull(usage);

            // ==================================
            // 6. 验证测试结果
            // ==================================

            assertEquals(
                    customLimit,
                    success.get()
            );

            assertEquals(
                    totalRequests - customLimit,
                    rejected.get()
            );

            assertEquals(
                    customLimit,
                    usage.getAdvisorCount()
            );

            System.out.println("配置额度：" + customLimit);

            System.out.println("成功次数：" + success.get());

            System.out.println("拒绝次数：" + rejected.get());

            System.out.println(
                    "数据库次数：" + usage.getAdvisorCount()
            );

        } finally {

            executor.shutdownNow();

            executor.awaitTermination(
                    30,
                    TimeUnit.SECONDS
            );

            // 清理测试数据
            dailyUsageMapper.delete(
                    new LambdaQueryWrapper<SmsAiDailyUsage>()
                            .eq(
                                    SmsAiDailyUsage::getUserId,
                                    userId
                            )
            );

            userQuotaMapper.delete(
                    new LambdaQueryWrapper<SmsAiUserQuota>()
                            .eq(
                                    SmsAiUserQuota::getUserId,
                                    userId
                            )
            );
        }
    }
}