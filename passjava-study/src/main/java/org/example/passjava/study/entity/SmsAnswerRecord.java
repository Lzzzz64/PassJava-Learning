package org.example.passjava.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 用户AI答题记录
 * @TableName sms_answer_record
 */
@TableName(value ="sms_answer_record")
@Data
public class SmsAnswerRecord {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 题目ID
     */
    private Long questionId;

    /**
     * 题目来源：BANK公共题库，AI专项题库
     */
    private String questionSource;

    /**
     * 用户答案
     */
    private String userAnswer;

    /**
     * 综合得分
     */
    private Integer totalScore;

    /**
     * 正确性得分
     */
    private Integer correctnessScore;

    /**
     * 完整性得分
     */
    private Integer completenessScore;

    /**
     * 逻辑得分
     */
    private Integer logicScore;

    /**
     * 表达得分
     */
    private Integer expressionScore;

    /**
     * AI详细分析结果
     */
    private Object evaluationResult;

    /**
     * 
     */
    private Date createTime;

    /**
     * 
     */
    private Date updateTime;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        SmsAnswerRecord other = (SmsAnswerRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getQuestionId() == null ? other.getQuestionId() == null : this.getQuestionId().equals(other.getQuestionId()))
            && (this.getUserAnswer() == null ? other.getUserAnswer() == null : this.getUserAnswer().equals(other.getUserAnswer()))
            && (this.getTotalScore() == null ? other.getTotalScore() == null : this.getTotalScore().equals(other.getTotalScore()))
            && (this.getCorrectnessScore() == null ? other.getCorrectnessScore() == null : this.getCorrectnessScore().equals(other.getCorrectnessScore()))
            && (this.getCompletenessScore() == null ? other.getCompletenessScore() == null : this.getCompletenessScore().equals(other.getCompletenessScore()))
            && (this.getLogicScore() == null ? other.getLogicScore() == null : this.getLogicScore().equals(other.getLogicScore()))
            && (this.getExpressionScore() == null ? other.getExpressionScore() == null : this.getExpressionScore().equals(other.getExpressionScore()))
            && (this.getEvaluationResult() == null ? other.getEvaluationResult() == null : this.getEvaluationResult().equals(other.getEvaluationResult()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getQuestionId() == null) ? 0 : getQuestionId().hashCode());
        result = prime * result + ((getUserAnswer() == null) ? 0 : getUserAnswer().hashCode());
        result = prime * result + ((getTotalScore() == null) ? 0 : getTotalScore().hashCode());
        result = prime * result + ((getCorrectnessScore() == null) ? 0 : getCorrectnessScore().hashCode());
        result = prime * result + ((getCompletenessScore() == null) ? 0 : getCompletenessScore().hashCode());
        result = prime * result + ((getLogicScore() == null) ? 0 : getLogicScore().hashCode());
        result = prime * result + ((getExpressionScore() == null) ? 0 : getExpressionScore().hashCode());
        result = prime * result + ((getEvaluationResult() == null) ? 0 : getEvaluationResult().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", userId=").append(userId);
        sb.append(", questionId=").append(questionId);
        sb.append(", userAnswer=").append(userAnswer);
        sb.append(", totalScore=").append(totalScore);
        sb.append(", correctnessScore=").append(correctnessScore);
        sb.append(", completenessScore=").append(completenessScore);
        sb.append(", logicScore=").append(logicScore);
        sb.append(", expressionScore=").append(expressionScore);
        sb.append(", evaluationResult=").append(evaluationResult);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append("]");
        return sb.toString();
    }
}