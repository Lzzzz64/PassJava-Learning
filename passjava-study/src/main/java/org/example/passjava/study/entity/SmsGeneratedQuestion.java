package org.example.passjava.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * AI个性化专项练习题
 * @TableName sms_generated_question
 */
@TableName(value ="sms_generated_question")
@Data
public class SmsGeneratedQuestion {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属用户ID
     */
    private Long userId;

    /**
     * AI生成题目
     */
    private String title;

    /**
     * 参考答案
     */
    private String referenceAnswer;

    /**
     * 题目解析
     */
    private String explanation;

    /**
     * 目标知识点
     */
    private String targetKnowledge;

    /**
     * 题目难度
     */
    private String difficulty;

    /**
     * 考察知识点
     */
    private String knowledgePoints;

    /**
     * RAG知识来源
     */
    private String sources;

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
        SmsGeneratedQuestion other = (SmsGeneratedQuestion) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getTitle() == null ? other.getTitle() == null : this.getTitle().equals(other.getTitle()))
            && (this.getReferenceAnswer() == null ? other.getReferenceAnswer() == null : this.getReferenceAnswer().equals(other.getReferenceAnswer()))
            && (this.getExplanation() == null ? other.getExplanation() == null : this.getExplanation().equals(other.getExplanation()))
            && (this.getTargetKnowledge() == null ? other.getTargetKnowledge() == null : this.getTargetKnowledge().equals(other.getTargetKnowledge()))
            && (this.getDifficulty() == null ? other.getDifficulty() == null : this.getDifficulty().equals(other.getDifficulty()))
            && (this.getKnowledgePoints() == null ? other.getKnowledgePoints() == null : this.getKnowledgePoints().equals(other.getKnowledgePoints()))
            && (this.getSources() == null ? other.getSources() == null : this.getSources().equals(other.getSources()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getTitle() == null) ? 0 : getTitle().hashCode());
        result = prime * result + ((getReferenceAnswer() == null) ? 0 : getReferenceAnswer().hashCode());
        result = prime * result + ((getExplanation() == null) ? 0 : getExplanation().hashCode());
        result = prime * result + ((getTargetKnowledge() == null) ? 0 : getTargetKnowledge().hashCode());
        result = prime * result + ((getDifficulty() == null) ? 0 : getDifficulty().hashCode());
        result = prime * result + ((getKnowledgePoints() == null) ? 0 : getKnowledgePoints().hashCode());
        result = prime * result + ((getSources() == null) ? 0 : getSources().hashCode());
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
        sb.append(", title=").append(title);
        sb.append(", referenceAnswer=").append(referenceAnswer);
        sb.append(", explanation=").append(explanation);
        sb.append(", targetKnowledge=").append(targetKnowledge);
        sb.append(", difficulty=").append(difficulty);
        sb.append(", knowledgePoints=").append(knowledgePoints);
        sb.append(", sources=").append(sources);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append("]");
        return sb.toString();
    }
}