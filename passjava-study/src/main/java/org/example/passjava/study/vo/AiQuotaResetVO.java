package org.example.passjava.study.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiQuotaResetVO {

    /**
     * 重置类型：SINGLE、ALL
     */
    private String operationType;

    /**
     * 目标用户ID
     */
    private Long targetUserId;

    /**
     * 重置日期
     */
    private LocalDate usageDate;

    /**
     * 实际受影响的记录数
     */
    private int affectedRows;
}