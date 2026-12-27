package org.example.passjava.study.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.passjava.study.entity.SmsAiConversation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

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

    @Update("""
    UPDATE sms_ai_conversation

    SET deleted = 1,

        memory_cleanup_status = 0,

        memory_cleanup_retry_count = 0,

        next_memory_cleanup_time = NOW(),

        update_time = NOW()

    WHERE conversation_id = #{conversationId}

      AND user_id = #{userId}

      AND deleted = 0
    """)
    int deleteAndScheduleCleanup(

            @Param("userId")
            Long userId,

            @Param("conversationId")
            String conversationId
    );

    @Select("""
    SELECT
        conversation_id AS conversationId,
        user_id AS userId

    FROM sms_ai_conversation

    WHERE deleted = 1

      AND next_memory_cleanup_time <= NOW()
  
      AND memory_cleanup_retry_count < #{maxRetryCount}

    ORDER BY next_memory_cleanup_time ASC,
             conversation_id ASC

    LIMIT #{limit}
    """)
    List<SmsAiConversation> selectDueMemoryCleanup(
            @Param("limit") int limit,
            @Param("maxRetryCount") int maxRetryCount
    );

    @Select("""
    SELECT COUNT(*)

    FROM sms_ai_conversation

    WHERE conversation_id = #{conversationId}

      AND user_id = #{userId}

      AND deleted = 1

      AND next_memory_cleanup_time <= NOW()
      
      AND memory_cleanup_retry_count < #{maxRetryCount}

    """)
    int countDueMemoryCleanup(

            @Param("userId")
            Long userId,

            @Param("conversationId")
            String conversationId,

            @Param("maxRetryCount")
            int maxRetryCount
    );

    @Update("""
    UPDATE sms_ai_conversation

    SET memory_cleanup_status = 1,

        next_memory_cleanup_time =
            DATE_ADD(NOW(), INTERVAL 1 DAY)

    WHERE conversation_id = #{conversationId}

      AND user_id = #{userId}

      AND deleted = 1
    """)
    int markMemoryCleanupSuccess(

            @Param("userId")
            Long userId,

            @Param("conversationId")
            String conversationId
    );

    @Update("""
    UPDATE sms_ai_conversation

    SET memory_cleanup_status = 0,

        memory_cleanup_retry_count =
            memory_cleanup_retry_count + 1,

        next_memory_cleanup_time =
            DATE_ADD(NOW(), INTERVAL 60 SECOND)

    WHERE conversation_id = #{conversationId}

      AND user_id = #{userId}

      AND deleted = 1
    """)
    int markMemoryCleanupFailure(

            @Param("userId")
            Long userId,

            @Param("conversationId")
            String conversationId
    );
}




