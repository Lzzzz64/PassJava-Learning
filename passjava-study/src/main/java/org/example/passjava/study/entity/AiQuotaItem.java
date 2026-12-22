package org.example.passjava.study.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AiQuotaItem {

    /**
     * AI业务类型
     */
    private String action;

    /**
     * AI功能描述
     */
    private String description;

    /**
     * 当前配置的每日额度
     */
    private int dailyLimit;

    /**
     * 已使用次数
     */
    private int usedCount;

    /**
     * 剩余额度
     */
    private int remainingCount;
}