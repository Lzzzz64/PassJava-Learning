package org.example.passjava.study.component;

import lombok.RequiredArgsConstructor;

import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.service.SmsAiDailyUsageService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AiRequestGuard {
    @Autowired
    private AiRateLimiter aiRateLimiter;
    @Autowired
    private SmsAiDailyUsageService smsAiDailyUsageService;

    /**
     * AI请求访问控制
     */
    public void acquire(
            Long userId,
            AiAction action
    ) {

        // ======================================
        // 第一层：Redis请求频率限制
        // ======================================

        aiRateLimiter.checkAndConsume(
                userId,
                action
        );

        // ======================================
        // 第二层：MySQL每日额度控制
        // ======================================

        smsAiDailyUsageService.consume(
                userId,
                action
        );
    }
}