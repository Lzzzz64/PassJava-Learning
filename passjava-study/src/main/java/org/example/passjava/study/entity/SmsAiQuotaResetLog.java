package org.example.passjava.study.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDate;
import java.util.Date;
import lombok.Data;

/**
 * 管理员AI额度重置日志表
 * @TableName sms_ai_quota_reset_log
 */
@TableName(value ="sms_ai_quota_reset_log")
@Data
public class SmsAiQuotaResetLog {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作管理员ID
     */
    private Long adminId;

    /**
     * 操作类型：SINGLE、ALL
     */
    private String operationType;

    /**
     * 目标用户ID，全局重置时为空
     */
    private Long targetUserId;

    /**
     * 重置的额度日期
     */
    private LocalDate usageDate;

    /**
     * 实际重置的记录数
     */
    private Integer affectedRows;

    /**
     * 操作时间
     */
    private Date createdAt;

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
        SmsAiQuotaResetLog other = (SmsAiQuotaResetLog) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getAdminId() == null ? other.getAdminId() == null : this.getAdminId().equals(other.getAdminId()))
            && (this.getOperationType() == null ? other.getOperationType() == null : this.getOperationType().equals(other.getOperationType()))
            && (this.getTargetUserId() == null ? other.getTargetUserId() == null : this.getTargetUserId().equals(other.getTargetUserId()))
            && (this.getUsageDate() == null ? other.getUsageDate() == null : this.getUsageDate().equals(other.getUsageDate()))
            && (this.getAffectedRows() == null ? other.getAffectedRows() == null : this.getAffectedRows().equals(other.getAffectedRows()))
            && (this.getCreatedAt() == null ? other.getCreatedAt() == null : this.getCreatedAt().equals(other.getCreatedAt()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getAdminId() == null) ? 0 : getAdminId().hashCode());
        result = prime * result + ((getOperationType() == null) ? 0 : getOperationType().hashCode());
        result = prime * result + ((getTargetUserId() == null) ? 0 : getTargetUserId().hashCode());
        result = prime * result + ((getUsageDate() == null) ? 0 : getUsageDate().hashCode());
        result = prime * result + ((getAffectedRows() == null) ? 0 : getAffectedRows().hashCode());
        result = prime * result + ((getCreatedAt() == null) ? 0 : getCreatedAt().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", adminId=").append(adminId);
        sb.append(", operationType=").append(operationType);
        sb.append(", targetUserId=").append(targetUserId);
        sb.append(", usageDate=").append(usageDate);
        sb.append(", affectedRows=").append(affectedRows);
        sb.append(", createdAt=").append(createdAt);
        sb.append("]");
        return sb.toString();
    }
}