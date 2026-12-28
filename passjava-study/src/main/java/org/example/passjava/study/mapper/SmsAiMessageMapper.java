package org.example.passjava.study.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.passjava.study.entity.SmsAiMessage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author 123456
* @description 针对表【sms_ai_message(用户AI会话消息表)】的数据库操作Mapper
* @createDate 2026-12-24 10:45:32
* @Entity org.example.passjava.study.entity.SmsAiMessage
*/
@Mapper
public interface SmsAiMessageMapper extends BaseMapper<SmsAiMessage> {
    @Select("""
    SELECT
        m.id,
        m.conversation_id AS conversationId,
        m.turn_id AS turnId,
        m.role,
        m.content,
        m.payload,
        m.create_time AS createTime

    FROM sms_ai_message m

    INNER JOIN (

        SELECT
            turn_id,
            MAX(id) AS last_id

        FROM sms_ai_message

        WHERE conversation_id = #{conversationId}

          AND turn_id != #{currentTurnId}

        GROUP BY turn_id

        HAVING
            SUM(CASE WHEN role = 'USER'
                     THEN 1 ELSE 0 END) = 1

        AND SUM(CASE WHEN role = 'ASSISTANT'
                     THEN 1 ELSE 0 END) = 1

        ORDER BY last_id DESC

        LIMIT #{turnLimit}

    ) recent_turns

    ON m.turn_id = recent_turns.turn_id

    INNER JOIN sms_ai_conversation c

    ON m.conversation_id = c.conversation_id

    WHERE m.conversation_id = #{conversationId}

      AND c.user_id = #{userId}

      AND c.deleted = 0

      AND m.role IN ('USER', 'ASSISTANT')

    ORDER BY m.id ASC
    """)
    List<SmsAiMessage> selectRecentCompletedMessages(

            @Param("userId")
            Long userId,

            @Param("conversationId")
            String conversationId,

            @Param("currentTurnId")
            String currentTurnId,

            @Param("turnLimit")
            int turnLimit
    );
}




