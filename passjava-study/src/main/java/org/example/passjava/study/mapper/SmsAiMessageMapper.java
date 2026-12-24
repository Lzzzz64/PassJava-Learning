package org.example.passjava.study.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.passjava.study.entity.SmsAiMessage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 123456
* @description 针对表【sms_ai_message(用户AI会话消息表)】的数据库操作Mapper
* @createDate 2026-12-24 10:45:32
* @Entity org.example.passjava.study.entity.SmsAiMessage
*/
@Mapper
public interface SmsAiMessageMapper extends BaseMapper<SmsAiMessage> {

}




