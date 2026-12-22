package org.example.passjava.study.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubmitQuotaUpdateRequest {

    /**
     * AI评分每日额度
     */
    @NotNull(message = "AI评分额度不能为空")
    @Min(value = 0, message = "AI评分额度不能小于0")
    @Max(value = 10000, message = "AI评分额度不能超过10000")
    private Integer scoreLimit;

    /**
     * AI画像每日额度
     */
    @NotNull(message = "AI画像额度不能为空")
    @Min(value = 0, message = "AI画像额度不能小于0")
    @Max(value = 10000, message = "AI画像额度不能超过10000")
    private Integer profileLimit;

    /**
     * AI专项出题每日额度
     */
    @NotNull(message = "AI出题额度不能为空")
    @Min(value = 0, message = "AI出题额度不能小于0")
    @Max(value = 10000, message = "AI出题额度不能超过10000")
    private Integer practiceLimit;

    /**
     * AI学习顾问每日额度
     */
    @NotNull(message = "AI学习顾问额度不能为空")
    @Min(value = 0, message = "AI学习顾问额度不能小于0")
    @Max(value = 10000, message = "AI学习顾问额度不能超过10000")
    private Integer advisorLimit;
}
