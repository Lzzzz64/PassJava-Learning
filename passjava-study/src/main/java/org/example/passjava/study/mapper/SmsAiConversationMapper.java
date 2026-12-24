package org.example.passjava.study.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.passjava.study.entity.SmsAiConversation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author 123456
* @description 针对表【sms_ai_conversation(用户AI会话表)】的数据库操作Mapper
* @createDate 2026-12-24 10:45:27
* @Entity org.example.passjava.study.entity.SmsAiConversation
*/
@Mapper
public interface SmsAiConversationMapper extends BaseMapper<SmsAiConversation> {
    @Select("""
    SELECT *
    FROM sms_ai_conversation
    WHERE conversation_id = #{conversationId}
      AND user_id = #{userId}
      AND deleted = 0
    FOR UPDATE
    """)
    SmsAiConversation selectOwnedForUpdate(
            @Param("userId") Long userId,
            @Param("conversationId") String conversationId
    );
}




