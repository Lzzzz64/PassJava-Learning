package org.example.passjava.study.component;

import org.example.passjava.study.entity.SmsAiQuotaResetLog;
import org.example.passjava.study.mapper.SmsAiDailyUsageMapper;
import org.example.passjava.study.mapper.SmsAiQuotaResetLogMapper;
import org.example.passjava.study.vo.AiQuotaResetVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Date;

@Component
public class AiQuotaResetExecutor {
    @Autowired
    private SmsAiQuotaResetLogMapper smsAiQuotaResetLogMapper;
    @Autowired
    private SmsAiDailyUsageMapper smsAiDailyUsageMapper;
    @Autowired
    @Qualifier("aiQuotaClock")
    private Clock aiQuotaClock;

    private static final String OPERATION_TYPE_SINGLE = "SINGLE";
    private static final String OPERATION_TYPE_ALL = "ALL";

    @Transactional(rollbackFor = Exception.class)
    public AiQuotaResetVO resetUserQuota(Long adminId, Long userId) {
        // 获取当天时间
        LocalDate today = LocalDate.now(aiQuotaClock);
        // 获取该操作具体时间
        Date now = new Date();
        // 重置指定用户当天ai使用额度，并返回影响行数
        int i = smsAiDailyUsageMapper.resetUserUsage(userId, today);

        // 组装数据库对象
        SmsAiQuotaResetLog smsAiQuotaResetLog = new SmsAiQuotaResetLog();
        smsAiQuotaResetLog.setAdminId(adminId);
        smsAiQuotaResetLog.setOperationType(OPERATION_TYPE_SINGLE);
        smsAiQuotaResetLog.setTargetUserId(userId);
        smsAiQuotaResetLog.setUsageDate(today);
        smsAiQuotaResetLog.setAffectedRows(i);
        smsAiQuotaResetLog.setCreatedAt(now);
        smsAiQuotaResetLogMapper.insert(smsAiQuotaResetLog);

        // 组装返回值
        AiQuotaResetVO aiQuotaResetVO = new AiQuotaResetVO();
        aiQuotaResetVO.setOperationType(OPERATION_TYPE_SINGLE);
        aiQuotaResetVO.setTargetUserId(userId);
        aiQuotaResetVO.setUsageDate(today);
        aiQuotaResetVO.setAffectedRows(i);
        return aiQuotaResetVO;
    }

    @Transactional(rollbackFor = Exception.class)
    public AiQuotaResetVO resetAllQuota(Long adminId) {
        // 获取当天时间
        LocalDate today = LocalDate.now(aiQuotaClock);
        // 获取该操作具体时间
        Date now = new Date();
        // 重置所有用户当天ai使用额度，并返回影响行数
        int i = smsAiDailyUsageMapper.resetAllUsage(today);

        // 组装数据库对象
        SmsAiQuotaResetLog smsAiQuotaResetLog = new SmsAiQuotaResetLog();
        smsAiQuotaResetLog.setAdminId(adminId);
        smsAiQuotaResetLog.setOperationType(OPERATION_TYPE_ALL);
        smsAiQuotaResetLog.setTargetUserId(null);
        smsAiQuotaResetLog.setUsageDate(today);
        smsAiQuotaResetLog.setAffectedRows(i);
        smsAiQuotaResetLog.setCreatedAt(now);
        smsAiQuotaResetLogMapper.insert(smsAiQuotaResetLog);

        // 组装返回值
        AiQuotaResetVO aiQuotaResetVO = new AiQuotaResetVO();
        aiQuotaResetVO.setOperationType(OPERATION_TYPE_ALL);
        aiQuotaResetVO.setTargetUserId(null);
        aiQuotaResetVO.setUsageDate(today);
        aiQuotaResetVO.setAffectedRows(i);
        return aiQuotaResetVO;
    }
}
