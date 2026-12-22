package org.example.passjava.study.entity;

import lombok.Data;

@Data
public class AiQuotaSnapshot {

    private Long userId;

    // ==========================================
    // 1. 用户额度配置
    // ==========================================

    private Integer scoreLimit;

    private Integer profileLimit;

    private Integer practiceLimit;

    private Integer advisorLimit;

    // ==========================================
    // 2. 当日使用次数
    // ==========================================

    private Integer scoreCount;

    private Integer profileCount;

    private Integer practiceCount;

    private Integer advisorCount;
}