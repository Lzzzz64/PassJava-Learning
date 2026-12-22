package org.example.passjava.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.passjava.study.dto.SubmitQuotaUpdateRequest;
import org.example.passjava.study.entity.AiQuotaSnapshot;
import org.example.passjava.study.entity.SmsAiUserQuota;

import java.time.LocalDate;

@Mapper
public interface SmsAiUserQuotaMapper
        extends BaseMapper<SmsAiUserQuota> {

    // ==========================================
    // 1. 初始化用户额度配置
    // ==========================================

    @Insert("""
        INSERT INTO sms_ai_user_quota (
            user_id
        )
        VALUES (
            #{userId}
        )
        ON DUPLICATE KEY UPDATE id = id
        """)
    int initUserQuota(
            @Param("userId") Long userId
    );

    // ==========================================
    // 2. 查询并锁定用户额度配置
    // ==========================================

    @Select("""
        SELECT *
        FROM sms_ai_user_quota
        WHERE user_id = #{userId}
        FOR UPDATE
        """)
    SmsAiUserQuota selectQuotaForUpdate(
            @Param("userId") Long userId
    );

    /**
     * 创建或修改用户额度配置
     */
    @Insert("""
    INSERT INTO sms_ai_user_quota (
        user_id,
        score_limit,
        profile_limit,
        practice_limit,
        advisor_limit
    )
    VALUES (
        #{userId},
        #{request.scoreLimit},
        #{request.profileLimit},
        #{request.practiceLimit},
        #{request.advisorLimit}
    )
    ON DUPLICATE KEY UPDATE
        score_limit = #{request.scoreLimit},
        profile_limit = #{request.profileLimit},
        practice_limit = #{request.practiceLimit},
        advisor_limit = #{request.advisorLimit}
    """)
    int upsertUserQuota(
            @Param("userId") Long userId,
            @Param("request") SubmitQuotaUpdateRequest request
    );
}