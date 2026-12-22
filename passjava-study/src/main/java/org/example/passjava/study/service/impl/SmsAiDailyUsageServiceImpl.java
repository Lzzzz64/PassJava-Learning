package org.example.passjava.study.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.passjava.study.component.AiQuotaInitializer;
import org.example.passjava.study.component.AiQuotaViewConverter;
import org.example.passjava.study.entity.AiQuotaItem;
import org.example.passjava.study.entity.AiQuotaSnapshot;
import org.example.passjava.study.entity.SmsAiDailyUsage;
import org.example.passjava.study.entity.SmsAiUserQuota;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.mapper.SmsAiUserQuotaMapper;
import org.example.passjava.study.service.SmsAiDailyUsageService;
import org.example.passjava.study.mapper.SmsAiDailyUsageMapper;
import org.example.passjava.study.vo.AiQuotaQueryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
* @author 123456
* @description 针对表【sms_ai_daily_usage(用户AI每日使用记录表)】的数据库操作Service实现
* @createDate 2026-12-21 14:40:34
*/
@Service
public class SmsAiDailyUsageServiceImpl extends ServiceImpl<SmsAiDailyUsageMapper, SmsAiDailyUsage>
    implements SmsAiDailyUsageService{
    @Autowired
    private SmsAiUserQuotaMapper smsAiUserQuotaMapper;
    @Autowired
    private AiQuotaInitializer aiQuotaInitializer;
    @Autowired
    private SmsAiDailyUsageMapper smsAiDailyUsageMapper;
    @Autowired
    @Qualifier("aiQuotaClock")
    private Clock aiQuotaClock;

    @Override
    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public void consume(Long userId, AiAction action) {
        // 1.获取当前的日期
        LocalDate today = LocalDate.now(aiQuotaClock);

        // 2.初试化用户额度
        aiQuotaInitializer.initUserQuota(userId);

        // 3.查询并锁定用户额度配置，配合Transactional来确保该方法执行完成后才会释放锁
        SmsAiUserQuota smsAiUserQuota = smsAiUserQuotaMapper.selectQuotaForUpdate(userId);
        if(smsAiUserQuota == null){
            throw new IllegalStateException(
                    "用户AI额度配置不存在"
            );
        }

        // 4.查询用户对应业务的额度上限
        int dailyLimit = getDailyLimit(smsAiUserQuota, action);

        // 5.初始化当前ai的使用情况
        aiQuotaInitializer.initDailyUsage(userId, today);

        // 6.执行原子额度扣减
        int updatedRows = switch (action) {
            case SCORE -> smsAiDailyUsageMapper.consumeScore(userId, today, dailyLimit);

            case PROFILE -> smsAiDailyUsageMapper.consumeProfile(userId, today, dailyLimit);

            case PRACTICE -> smsAiDailyUsageMapper.consumePractice(userId, today, dailyLimit);

            case ADVISOR -> smsAiDailyUsageMapper.consumeAdvisor(userId, today, dailyLimit);
        };

        // 7. 判断额度是否扣减成功
        if (updatedRows == 0) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,

                    action.getDescription()
                            + "今日使用额度已用完"
            );
        }
    }

    @Override
    public AiQuotaQueryVO getTodayQuota(Long userId) {
        // 1.获取当前的日期
        LocalDate today = LocalDate.now(aiQuotaClock);

        // 2.查询数据库当前额度情况
        AiQuotaSnapshot aiQuotaSnapshot = smsAiDailyUsageMapper.selectTodayQuota(userId, LocalDate.now(aiQuotaClock));

        // 3. 如果用户没有额度配置，进行懒初始化
        if (aiQuotaSnapshot == null) {

            aiQuotaInitializer.initUserQuota(userId);

            // 重新查询
            aiQuotaSnapshot = smsAiDailyUsageMapper.selectTodayQuota(
                    userId,
                    today
            );
        }
        if (aiQuotaSnapshot == null) {
            throw new IllegalStateException(
                    "用户AI额度配置初始化失败"
            );
        }

        // 4. 将数据库查询结果转换为响应DTO
        List<AiQuotaItem> quotas = AiQuotaViewConverter.toItems(aiQuotaSnapshot);

        // 5. 返回完整额度信息
        return new AiQuotaQueryVO(
                today,
                quotas
        );

    }

    // 获取对应业务的额度上限
    private int getDailyLimit(
            SmsAiUserQuota quota,
            AiAction action
    ) {

        return switch (action) {

            case SCORE -> quota.getScoreLimit();

            case PROFILE -> quota.getProfileLimit();

            case PRACTICE -> quota.getPracticeLimit();

            case ADVISOR -> quota.getAdvisorLimit();
        };
    }
}




