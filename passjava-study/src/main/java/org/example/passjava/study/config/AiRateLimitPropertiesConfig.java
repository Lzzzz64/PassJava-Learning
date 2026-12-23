package org.example.passjava.study.config;

import jakarta.validation.constraints.Min;
import lombok.Data;
import org.example.passjava.study.enums.AiAction;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

// 限流配置类
@Data
@Component
@Validated
@ConfigurationProperties(
        prefix = "passjava.ai-rate-limit"
)
public class AiRateLimitPropertiesConfig {
    /**
     * 限流时间窗口
     */
    @Min(1)
    private int windowSeconds = 60;

    /**
     * AI评分请求限制
     */
    @Min(1)
    private int scoreLimit = 10;

    /**
     * AI画像请求限制
     */
    @Min(1)
    private int profileLimit = 3;

    /**
     * AI出题请求限制
     */
    @Min(1)
    private int practiceLimit = 3;

    /**
     * AI学习顾问请求限制
     */
    @Min(1)
    private int advisorLimit = 5;

    /**
     * 根据AI业务类型获取限流阈值
     */
    public int getLimit(AiAction action) {

        return switch (action) {

            case SCORE -> scoreLimit;

            case PROFILE -> profileLimit;

            case PRACTICE -> practiceLimit;

            case ADVISOR -> advisorLimit;
        };
    }
}
