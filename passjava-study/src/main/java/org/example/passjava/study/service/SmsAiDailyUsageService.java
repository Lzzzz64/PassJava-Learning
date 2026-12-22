package org.example.passjava.study.service;

import org.example.passjava.study.entity.SmsAiDailyUsage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.vo.AiQuotaQueryVO;

/**
* @author 123456
* @description 针对表【sms_ai_daily_usage(用户AI每日使用记录表)】的数据库操作Service
* @createDate 2026-12-21 14:40:34
*/
public interface SmsAiDailyUsageService extends IService<SmsAiDailyUsage> {
    /**
     * 消耗一次指定的AI使用额度
     *
     * @param userId 用户ID
     * @param action AI功能类型
     */
    void consume(Long userId, AiAction action);

    /**
     * 查询用户今日AI额度
     */
    AiQuotaQueryVO getTodayQuota(Long userId);
}
