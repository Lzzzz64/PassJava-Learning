package org.example.passjava.study.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.passjava.study.component.AiQuotaInitializer;
import org.example.passjava.study.entity.SmsAiUserQuota;
import org.example.passjava.study.enums.AiAction;
import org.example.passjava.study.mapper.SmsAiDailyUsageMapper;
import org.example.passjava.study.service.SmsAiUserQuotaService;
import org.example.passjava.study.mapper.SmsAiUserQuotaMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;

/**
* @author 123456
* @description 针对表【sms_ai_user_quota(用户AI额度配置表)】的数据库操作Service实现
* @createDate 2026-12-21 14:40:38
*/
@Service
public class SmsAiUserQuotaServiceImpl extends ServiceImpl<SmsAiUserQuotaMapper, SmsAiUserQuota>
    implements SmsAiUserQuotaService{

}




