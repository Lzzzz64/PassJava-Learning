package org.example.passjava.study.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.passjava.study.entity.SmsAiMessage;
import org.example.passjava.study.service.SmsAiMessageService;
import org.example.passjava.study.mapper.SmsAiMessageMapper;
import org.springframework.stereotype.Service;

/**
* @author 123456
* @description 针对表【sms_ai_message(用户AI会话消息表)】的数据库操作Service实现
* @createDate 2026-12-24 10:45:32
*/
@Service
public class SmsAiMessageServiceImpl extends ServiceImpl<SmsAiMessageMapper, SmsAiMessage>
    implements SmsAiMessageService{

}




