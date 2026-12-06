package org.example.passjava.study.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AnswerOverviewVO {

    /**
     * 总答题数
     */
    private Long totalAnswers;

    /**
     * 平均分
     */
    private BigDecimal averageScore;

    /**
     * 最高分
     */
    private Integer highestScore;

    /**
     * 最低分
     */
    private Integer lowestScore;

    /**
     * 核心知识正确率
     */
    private BigDecimal correctnessRate;

    /**
     * 知识点完整性
     */
    private BigDecimal completenessRate;

    /**
     * 逻辑理解
     */
    private BigDecimal logicRate;

    /**
     * 表达能力
     */
    private BigDecimal expressionRate;
}