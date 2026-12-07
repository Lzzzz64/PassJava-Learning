package org.example.passjava.study.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class AiProfileResponse {
    private UserProfile profile;

    @JsonProperty("total_answers")
    private Integer totalAnswers;

    @JsonProperty("average_score")
    private Double averageScore;

    @Data
    public static class UserProfile {
        /**
         * 整体水平：beginner、intermediate、advanced
         */
        @JsonProperty("overall_level")
        private String overallLevel;

        /**
         * 用户整体技术水平分析
         */
        @JsonProperty("overall_analysis")
        private String overallAnalysis;

        /**
         * 用户优势
         */
        private List<ProfileStrength> strengths;

        /**
         * 用户薄弱点
         */
        private List<ProfileWeakness> weaknesses;

        /**
         * 个性化学习建议
         */
        @JsonProperty("learning_suggestions")
        private List<LearningSuggestion> learningSuggestions;

        /**
         * 用户知识画像总结
         */
        private String summary;
    }


    @Data
    public static class ProfileStrength {
        /**
         * 优势名称
         */
        private String name;

        /**
         * 优势说明
         */
        private String description;
    }

    @Data
    public static class ProfileWeakness {
        /**
         * 薄弱知识点或能力维度
         */
        private String knowledge;

        /**
         * 薄弱原因分析
         */
        private String reason;

        /**
         * 优先级：high、medium、low
         */
        private String priority;
    }

    @Data
    public static class LearningSuggestion {
        /**
         * 建议学习的知识点
         */
        private String knowledge;

        /**
         * 推荐学习原因
         */
        private String reason;

        /**
         * 具体学习行动
         */
        private String action;
    }
}
