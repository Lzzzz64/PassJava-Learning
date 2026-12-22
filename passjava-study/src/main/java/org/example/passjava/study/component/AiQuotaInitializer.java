package org.example.passjava.study.component;

import lombok.RequiredArgsConstructor;
import org.example.passjava.study.mapper.SmsAiDailyUsageMapper;
import org.example.passjava.study.mapper.SmsAiUserQuotaMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class AiQuotaInitializer {
    @Autowired
    private SmsAiUserQuotaMapper userQuotaMapper;
    @Autowired
    private SmsAiDailyUsageMapper dailyUsageMapper;

    // ==========================================
    // 1. 初始化用户额度配置
    // ==========================================

    public void initUserQuota(Long userId) {

        userQuotaMapper.initUserQuota(userId);
    }

    // ==========================================
    // 2. 初始化当天使用记录
    // ==========================================

    public void initDailyUsage(
            Long userId,
            LocalDate usageDate
    ) {

        dailyUsageMapper.initDailyUsage(
                userId,
                usageDate
        );
    }
}