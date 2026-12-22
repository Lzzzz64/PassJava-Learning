package org.example.passjava.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 用户AI额度配置表
 * @TableName sms_ai_user_quota
 */
@TableName(value ="sms_ai_user_quota")
@Data
public class SmsAiUserQuota {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * AI评分每日额度
     */
    private Integer scoreLimit;

    /**
     * AI画像每日额度
     */
    private Integer profileLimit;

    /**
     * AI出题每日额度
     */
    private Integer practiceLimit;

    /**
     * AI顾问每日额度
     */
    private Integer advisorLimit;

    /**
     * 
     */
    private Date createdAt;

    /**
     * 
     */
    private Date updatedAt;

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
        SmsAiUserQuota other = (SmsAiUserQuota) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getScoreLimit() == null ? other.getScoreLimit() == null : this.getScoreLimit().equals(other.getScoreLimit()))
            && (this.getProfileLimit() == null ? other.getProfileLimit() == null : this.getProfileLimit().equals(other.getProfileLimit()))
            && (this.getPracticeLimit() == null ? other.getPracticeLimit() == null : this.getPracticeLimit().equals(other.getPracticeLimit()))
            && (this.getAdvisorLimit() == null ? other.getAdvisorLimit() == null : this.getAdvisorLimit().equals(other.getAdvisorLimit()))
            && (this.getCreatedAt() == null ? other.getCreatedAt() == null : this.getCreatedAt().equals(other.getCreatedAt()))
            && (this.getUpdatedAt() == null ? other.getUpdatedAt() == null : this.getUpdatedAt().equals(other.getUpdatedAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getScoreLimit() == null) ? 0 : getScoreLimit().hashCode());
        result = prime * result + ((getProfileLimit() == null) ? 0 : getProfileLimit().hashCode());
        result = prime * result + ((getPracticeLimit() == null) ? 0 : getPracticeLimit().hashCode());
        result = prime * result + ((getAdvisorLimit() == null) ? 0 : getAdvisorLimit().hashCode());
        result = prime * result + ((getCreatedAt() == null) ? 0 : getCreatedAt().hashCode());
        result = prime * result + ((getUpdatedAt() == null) ? 0 : getUpdatedAt().hashCode());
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
        sb.append(", scoreLimit=").append(scoreLimit);
        sb.append(", profileLimit=").append(profileLimit);
        sb.append(", practiceLimit=").append(practiceLimit);
        sb.append(", advisorLimit=").append(advisorLimit);
        sb.append(", createdAt=").append(createdAt);
        sb.append(", updatedAt=").append(updatedAt);
        sb.append("]");
        return sb.toString();
    }
}