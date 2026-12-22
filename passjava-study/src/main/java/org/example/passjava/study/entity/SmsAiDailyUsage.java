package org.example.passjava.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 用户AI每日使用记录表
 * @TableName sms_ai_daily_usage
 */
@TableName(value ="sms_ai_daily_usage")
@Data
public class SmsAiDailyUsage {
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
     * 使用日期
     */
    private Date usageDate;

    /**
     * 
     */
    private Integer scoreCount;

    /**
     * 
     */
    private Integer profileCount;

    /**
     * 
     */
    private Integer practiceCount;

    /**
     * 
     */
    private Integer advisorCount;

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
        SmsAiDailyUsage other = (SmsAiDailyUsage) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getUsageDate() == null ? other.getUsageDate() == null : this.getUsageDate().equals(other.getUsageDate()))
            && (this.getScoreCount() == null ? other.getScoreCount() == null : this.getScoreCount().equals(other.getScoreCount()))
            && (this.getProfileCount() == null ? other.getProfileCount() == null : this.getProfileCount().equals(other.getProfileCount()))
            && (this.getPracticeCount() == null ? other.getPracticeCount() == null : this.getPracticeCount().equals(other.getPracticeCount()))
            && (this.getAdvisorCount() == null ? other.getAdvisorCount() == null : this.getAdvisorCount().equals(other.getAdvisorCount()))
            && (this.getCreatedAt() == null ? other.getCreatedAt() == null : this.getCreatedAt().equals(other.getCreatedAt()))
            && (this.getUpdatedAt() == null ? other.getUpdatedAt() == null : this.getUpdatedAt().equals(other.getUpdatedAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getUsageDate() == null) ? 0 : getUsageDate().hashCode());
        result = prime * result + ((getScoreCount() == null) ? 0 : getScoreCount().hashCode());
        result = prime * result + ((getProfileCount() == null) ? 0 : getProfileCount().hashCode());
        result = prime * result + ((getPracticeCount() == null) ? 0 : getPracticeCount().hashCode());
        result = prime * result + ((getAdvisorCount() == null) ? 0 : getAdvisorCount().hashCode());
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
        sb.append(", usageDate=").append(usageDate);
        sb.append(", scoreCount=").append(scoreCount);
        sb.append(", profileCount=").append(profileCount);
        sb.append(", practiceCount=").append(practiceCount);
        sb.append(", advisorCount=").append(advisorCount);
        sb.append(", createdAt=").append(createdAt);
        sb.append(", updatedAt=").append(updatedAt);
        sb.append("]");
        return sb.toString();
    }
}