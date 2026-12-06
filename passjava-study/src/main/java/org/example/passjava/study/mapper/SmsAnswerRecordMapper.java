package org.example.passjava.study.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.passjava.study.entity.SmsAnswerRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;
import java.util.Map;

/**
* @author 123456
* @description 针对表【sms_answer_record(用户AI答题记录)】的数据库操作Mapper
* @createDate 2026-12-05 15:30:33
* @Entity org.example.passjava.study.entity.SmsAnswerRecord
*/
@Mapper
public interface SmsAnswerRecordMapper extends BaseMapper<SmsAnswerRecord> {
    @Select("""
    SELECT
        COUNT(*) AS totalAnswers,

        ROUND(AVG(total_score), 2) AS averageScore,

        MAX(total_score) AS highestScore,

        MIN(total_score) AS lowestScore,

        ROUND(
            AVG(correctness_score) / 50 * 100,
            2
        ) AS correctnessRate,

        ROUND(
            AVG(completeness_score) / 25 * 100,
            2
        ) AS completenessRate,

        ROUND(
            AVG(logic_score) / 15 * 100,
            2
        ) AS logicRate,

        ROUND(
            AVG(expression_score) / 10 * 100,
            2
        ) AS expressionRate

    FROM sms_answer_record

    WHERE user_id = #{userId}
    """)
    Map<String, Object> selectAnswerOverview(
            @Param("userId") Long userId
    );

    @Select("""
    SELECT
        question_id,
        evaluation_result,
        create_time

    FROM sms_answer_record

    WHERE user_id = #{userId}

    ORDER BY create_time DESC
    """)
    List<SmsAnswerRecord> selectUserEvaluationRecords(
            @Param("userId") Long userId
    );
}




