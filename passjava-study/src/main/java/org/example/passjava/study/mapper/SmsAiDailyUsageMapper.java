package org.example.passjava.study.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.*;
import org.example.passjava.study.entity.AiQuotaSnapshot;
import org.example.passjava.study.entity.SmsAiDailyUsage;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SmsAiDailyUsageMapper
        extends BaseMapper<SmsAiDailyUsage> {

    // ==========================================
    // 1. 初始化每日使用记录
    // ==========================================

    @Insert("""
        INSERT INTO sms_ai_daily_usage (
            user_id,
            usage_date
        )
        VALUES (
            #{userId},
            #{usageDate}
        )
        ON DUPLICATE KEY UPDATE id = id
        """)
    int initDailyUsage(
            @Param("userId") Long userId,
            @Param("usageDate") LocalDate usageDate
    );

    // ==========================================
    // 2. 消耗AI评分额度
    // ==========================================

    @Update("""
        UPDATE sms_ai_daily_usage
        SET score_count = score_count + 1
        WHERE user_id = #{userId}
          AND usage_date = #{usageDate}
          AND score_count < #{limit}
        """)
    int consumeScore(
            @Param("userId") Long userId,
            @Param("usageDate") LocalDate usageDate,
            @Param("limit") int limit
    );

    // ==========================================
    // 3. 消耗AI画像额度
    // ==========================================

    @Update("""
        UPDATE sms_ai_daily_usage
        SET profile_count = profile_count + 1
        WHERE user_id = #{userId}
          AND usage_date = #{usageDate}
          AND profile_count < #{limit}
        """)
    int consumeProfile(
            @Param("userId") Long userId,
            @Param("usageDate") LocalDate usageDate,
            @Param("limit") int limit
    );

    // ==========================================
    // 4. 消耗AI出题额度
    // ==========================================

    @Update("""
        UPDATE sms_ai_daily_usage
        SET practice_count = practice_count + 1
        WHERE user_id = #{userId}
          AND usage_date = #{usageDate}
          AND practice_count < #{limit}
        """)
    int consumePractice(
            @Param("userId") Long userId,
            @Param("usageDate") LocalDate usageDate,
            @Param("limit") int limit
    );

    // ==========================================
    // 5. 消耗AI学习顾问额度
    // ==========================================

    @Update("""
        UPDATE sms_ai_daily_usage
        SET advisor_count = advisor_count + 1
        WHERE user_id = #{userId}
          AND usage_date = #{usageDate}
          AND advisor_count < #{limit}
        """)
    int consumeAdvisor(
            @Param("userId") Long userId,
            @Param("usageDate") LocalDate usageDate,
            @Param("limit") int limit
    );

    /**
     * 查询用户当日AI额度快照
     */
    @Select("""
    SELECT
        q.user_id AS userId,

        q.score_limit AS scoreLimit,
        q.profile_limit AS profileLimit,
        q.practice_limit AS practiceLimit,
        q.advisor_limit AS advisorLimit,

        COALESCE(u.score_count, 0) AS scoreCount,
        COALESCE(u.profile_count, 0) AS profileCount,
        COALESCE(u.practice_count, 0) AS practiceCount,
        COALESCE(u.advisor_count, 0) AS advisorCount

    FROM sms_ai_user_quota q

    LEFT JOIN sms_ai_daily_usage u
        ON q.user_id = u.user_id
        AND u.usage_date = #{usageDate}

    WHERE q.user_id = #{userId}
    """)
    AiQuotaSnapshot selectTodayQuota(
            @Param("userId") Long userId,
            @Param("usageDate") LocalDate usageDate
    );

    /**
     * 分页查询已经初始化AI额度的用户
     */
    @Select("""
    SELECT
        q.user_id AS userId,

        q.score_limit AS scoreLimit,
        q.profile_limit AS profileLimit,
        q.practice_limit AS practiceLimit,
        q.advisor_limit AS advisorLimit,

        COALESCE(u.score_count, 0) AS scoreCount,
        COALESCE(u.profile_count, 0) AS profileCount,
        COALESCE(u.practice_count, 0) AS practiceCount,
        COALESCE(u.advisor_count, 0) AS advisorCount

    FROM sms_ai_user_quota q

    LEFT JOIN sms_ai_daily_usage u
        ON q.user_id = u.user_id
        AND u.usage_date = #{usageDate}

    ORDER BY q.user_id ASC
    """)
    IPage<AiQuotaSnapshot> selectQuotaPage(
            IPage<AiQuotaSnapshot> page,
            @Param("usageDate") LocalDate usageDate
    );

    /**
     * 重置指定用户当日AI使用次数
     */
    @Update("""
    UPDATE sms_ai_daily_usage

    SET score_count = 0,
        profile_count = 0,
        practice_count = 0,
        advisor_count = 0

    WHERE user_id = #{userId}
      AND usage_date = #{usageDate}

      AND (
          score_count != 0
          OR profile_count != 0
          OR practice_count != 0
          OR advisor_count != 0
      )
    """)
    int resetUserUsage(
            @Param("userId") Long userId,
            @Param("usageDate") LocalDate usageDate
    );

    /**
     * 重置全部用户当日AI使用次数
     */
    @Update("""
    UPDATE sms_ai_daily_usage

    SET score_count = 0,
        profile_count = 0,
        practice_count = 0,
        advisor_count = 0

    WHERE usage_date = #{usageDate}

      AND (
          score_count != 0
          OR profile_count != 0
          OR practice_count != 0
          OR advisor_count != 0
      )
    """)
    int resetAllUsage(
            @Param("usageDate") LocalDate usageDate
    );
}